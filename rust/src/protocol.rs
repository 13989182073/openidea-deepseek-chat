//! Pure logic for the DeepSeek chat panel: request bodies, SSE parsing and
//! small helpers. Nothing here touches the IDE, so it is unit-tested with
//! plain `cargo test`.

use serde::{Deserialize, Serialize};
use serde_json::{Value, json};

pub const SYSTEM_PROMPT: &str = "You are DeepSeek, answering through the community plugin \"DeepSeek Quick Ask\" inside OpenIDEA. \
You are not OpenIDEA's built-in assistant, not an official OpenIDEA product, and not an official DeepSeek product. \
Answer in the language the user writes in. Use attached images and video frames when they matter. \
You cannot edit files, run commands, or read the user's project; say so if asked. \
Keep answers practical and short unless the user asks for detail.";

#[derive(Clone, Debug, Default, Serialize, Deserialize)]
pub struct StoredImage {
    pub name: String,
    /// A small data URL kept for the history list. The full image is not kept.
    #[serde(default)]
    pub thumb: String,
}

#[derive(Clone, Debug, Default, Serialize, Deserialize)]
pub struct StoredMessage {
    pub role: String,
    pub text: String,
    /// Bounded text-attachment content sent with this turn. Kept apart from
    /// `text` so the history bubble stays short, while follow-up requests still
    /// carry the file contents the model saw on the first turn.
    #[serde(default, skip_serializing_if = "String::is_empty")]
    pub context: String,
    #[serde(default)]
    pub images: Vec<StoredImage>,
    #[serde(default)]
    pub created: u64,
}

#[derive(Clone, Debug, Default, Serialize, Deserialize)]
pub struct Conversation {
    pub id: String,
    pub title: String,
    pub updated: u64,
    #[serde(default)]
    pub messages: Vec<StoredMessage>,
}

#[derive(Clone, Debug, Default, Serialize, Deserialize)]
pub struct ChatIndexEntry {
    pub id: String,
    pub title: String,
    pub updated: u64,
}

/// An image on its way to the model: full data URL plus a small thumbnail for
/// the local history.
#[derive(Clone, Debug, Default)]
pub struct OutImage {
    pub name: String,
    pub data: String,
    pub thumb: String,
}

#[derive(Clone, Debug, Default)]
pub struct OutFrame {
    pub time: f64,
    pub data: String,
}

#[derive(Clone, Debug, Default)]
pub struct OutVideo {
    pub name: String,
    pub duration: f64,
    pub frames: Vec<OutFrame>,
    /// A small data URL for the local history.
    pub thumb: String,
}

#[derive(Clone, Debug, Default)]
pub struct OutFile {
    pub name: String,
    pub text: String,
}

#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub struct Usage {
    pub input: u64,
    pub output: u64,
}

#[derive(Clone, Debug, Default, PartialEq, Eq)]
pub struct SseUpdate {
    pub delta: Option<String>,
    pub reasoning: Option<String>,
    pub usage: Option<Usage>,
    pub error: Option<String>,
    pub done: bool,
}

pub fn format_time(seconds: f64) -> String {
    let total = seconds.max(0.0).round() as u64;
    format!("{:02}:{:02}", total / 60, total % 60)
}

pub fn truncate(text: &str, max_chars: usize) -> String {
    let mut out = String::new();
    for (i, ch) in text.chars().enumerate() {
        if i >= max_chars {
            out.push('…');
            break;
        }
        out.push(ch);
    }
    out
}

/// Text sent to the model for a user turn: the typed prompt plus bounded
/// text-attachment contents. `start_send` stores the same string as
/// [`StoredMessage::context`] so follow-up turns keep the attachments.
pub fn user_text_with_files(user_text: &str, files: &[OutFile]) -> String {
    let mut text = user_text.trim().to_string();
    for file in files {
        let body = truncate(&file.text, 20_000);
        text.push_str(&format!("\n\n[Attached file: {}]\n{}", file.name, body));
    }
    truncate(&text, 60_000)
}

pub fn title_from(text: &str, has_images: bool, has_video: bool) -> String {
    let line = text.lines().map(str::trim).find(|l| !l.is_empty()).unwrap_or("");
    if !line.is_empty() {
        return truncate(line, 42);
    }
    if has_video {
        "视频对话".into()
    } else if has_images {
        "图片对话".into()
    } else {
        "新对话".into()
    }
}

/// Builds the OpenAI-compatible `/chat/completions` body.
///
/// History is sent as text only: images from older turns are represented by
/// their labels, because the local history keeps thumbnails, not the originals.
/// The current turn carries the full image and frame payloads.
pub fn build_body(
    model: &str,
    history: &[StoredMessage],
    user_text: &str,
    images: &[OutImage],
    video: Option<&OutVideo>,
    files: &[OutFile],
    max_context: usize,
    default_prompt: &str,
) -> Value {
    let mut messages = vec![json!({ "role": "system", "content": SYSTEM_PROMPT })];

    let start = history.len().saturating_sub(max_context.max(2).min(60));
    for message in &history[start..] {
        if message.role != "user" && message.role != "assistant" {
            continue;
        }
        // `context` keeps text-attachment contents from the original turn;
        // fall back to the visible text for old conversations and answers.
        let content = if message.context.trim().is_empty() { &message.text } else { &message.context };
        if content.trim().is_empty() {
            continue;
        }
        messages.push(json!({ "role": message.role, "content": content }));
    }

    let text = user_text_with_files(user_text, files);

    let mut parts: Vec<Value> = Vec::new();
    if !text.is_empty() {
        parts.push(json!({ "type": "text", "text": text }));
    }
    for image in images {
        parts.push(json!({ "type": "text", "text": format!("[Image: {}]", image.name) }));
        parts.push(json!({ "type": "image_url", "image_url": { "url": image.data } }));
    }
    if let Some(video) = video {
        parts.push(json!({
            "type": "text",
            "text": format!(
                "[Video: {} · {} · {} frames sampled across the clip]",
                video.name,
                format_time(video.duration),
                video.frames.len()
            )
        }));
        for frame in &video.frames {
            parts.push(json!({ "type": "text", "text": format!("[frame at {}]", format_time(frame.time)) }));
            parts.push(json!({ "type": "image_url", "image_url": { "url": frame.data } }));
        }
    }

    let has_image_parts = images.iter().any(|_| true) || video.is_some_and(|v| !v.frames.is_empty());
    let content = if has_image_parts {
        if text.is_empty() && !default_prompt.is_empty() {
            parts.insert(0, json!({ "type": "text", "text": default_prompt }));
        }
        Value::Array(parts)
    } else {
        Value::String(text)
    };

    messages.push(json!({ "role": "user", "content": content }));

    json!({
        "model": model,
        "messages": messages,
        "stream": true,
        "stream_options": { "include_usage": true }
    })
}

/// Parses one SSE `data:` payload from a chat-completions stream.
pub fn parse_sse(data: &str) -> SseUpdate {
    let data = data.trim();
    if data == "[DONE]" {
        return SseUpdate { done: true, ..SseUpdate::default() };
    }
    let Ok(value) = serde_json::from_str::<Value>(data) else {
        return SseUpdate::default();
    };

    if let Some(error) = value.get("error") {
        let message = error
            .get("message")
            .and_then(Value::as_str)
            .or_else(|| error.as_str())
            .unwrap_or("DeepSeek returned an error");
        return SseUpdate { error: Some(redact_secrets(message)), ..SseUpdate::default() };
    }

    let usage = value.get("usage").and_then(|u| {
        let input = u.get("prompt_tokens").and_then(Value::as_u64).unwrap_or(0);
        let output = u.get("completion_tokens").and_then(Value::as_u64).unwrap_or(0);
        (input > 0 || output > 0).then_some(Usage { input, output })
    });

    let choice = value.get("choices").and_then(|c| c.get(0));
    let delta = choice.and_then(|c| c.get("delta"));
    let content = delta
        .and_then(|d| d.get("content"))
        .and_then(Value::as_str)
        .filter(|s| !s.is_empty())
        .map(str::to_string);
    let reasoning = delta
        .and_then(|d| d.get("reasoning_content"))
        .and_then(Value::as_str)
        .filter(|s| !s.is_empty())
        .map(str::to_string);

    SseUpdate { delta: content, reasoning, usage, error: None, done: false }
}

pub fn export_markdown(conversation: &Conversation) -> String {
    let mut out = format!("# {}\n\n", if conversation.title.is_empty() { "DeepSeek" } else { &conversation.title });
    for message in &conversation.messages {
        let who = if message.role == "assistant" { "DeepSeek" } else { "You" };
        out.push_str(&format!("**{who}**\n\n"));
        if !message.text.trim().is_empty() {
            out.push_str(message.text.trim());
            out.push_str("\n\n");
        }
        for image in &message.images {
            out.push_str(&format!("_[image: {}]_\n\n", image.name));
        }
    }
    out
}

/// Masks API-key-looking tokens before an error is shown or logged. The
/// plugin never has the real key (the host injects `{{secret:...}}`), but a
/// server or transport error could echo it; this keeps it out of logs, toasts
/// and any future copy of an error string.
pub fn redact_secrets(text: &str) -> String {
    let mut out = String::with_capacity(text.len());
    let mut rest = text;
    loop {
        let sk = rest.find("sk-");
        let bearer = rest.to_ascii_lowercase().find("bearer ");
        let next = match (sk, bearer) {
            (Some(a), Some(b)) => Some((a.min(b), a <= b)),
            (Some(a), None) => Some((a, true)),
            (None, Some(b)) => Some((b, false)),
            (None, None) => None,
        };
        let Some((pos, is_sk)) = next else {
            out.push_str(rest);
            break;
        };
        out.push_str(&rest[..pos]);
        if is_sk {
            out.push_str("sk-***");
            let tail = &rest[pos + 3..];
            let end = tail
                .find(|c: char| !(c.is_ascii_alphanumeric() || c == '-' || c == '_'))
                .unwrap_or(tail.len());
            rest = &tail[end..];
        } else {
            out.push_str("Bearer ***");
            let tail = &rest[pos + 7..];
            let end = tail.find(|c: char| c.is_whitespace() || c == '"' || c == '\u{27}').unwrap_or(tail.len());
            rest = &tail[end..];
        }
    }
    out
}

/// Human-readable error from a non-200 response body.
pub fn error_from_body(body: &str) -> String {
    if let Ok(value) = serde_json::from_str::<Value>(body) {
        if let Some(message) = value
            .get("error")
            .and_then(|e| e.get("message"))
            .and_then(Value::as_str)
            .or_else(|| value.get("message").and_then(Value::as_str))
        {
            return redact_secrets(message);
        }
    }
    let cleaned = body.trim();
    if cleaned.is_empty() {
        "DeepSeek returned an empty error response".into()
    } else {
        redact_secrets(&truncate(cleaned, 300))
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn parses_content_and_reasoning() {
        let update = parse_sse(
            r#"{"choices":[{"delta":{"content":"你好"},"finish_reason":null}]}"#,
        );
        assert_eq!(update.delta.as_deref(), Some("你好"));
        assert!(!update.done);

        let update = parse_sse(r#"{"choices":[{"delta":{"reasoning_content":"想一下"}}]}"#);
        assert_eq!(update.reasoning.as_deref(), Some("想一下"));
    }

    #[test]
    fn parses_done_usage_and_errors() {
        assert!(parse_sse("[DONE]").done);
        let update = parse_sse(
            r#"{"choices":[],"usage":{"prompt_tokens":12,"completion_tokens":34}}"#,
        );
        assert_eq!(update.usage, Some(Usage { input: 12, output: 34 }));
        let update = parse_sse(r#"{"error":{"message":"Invalid API key"}}"#);
        assert_eq!(update.error.as_deref(), Some("Invalid API key"));
    }

    #[test]
    fn builds_a_multimodal_user_turn_and_limits_history() {
        let history: Vec<StoredMessage> = (0..30)
            .map(|i| StoredMessage {
                role: if i % 2 == 0 { "user".into() } else { "assistant".into() },
                text: format!("message {i}"),
                ..StoredMessage::default()
            })
            .collect();
        let images = vec![OutImage {
            name: "shot.png".into(),
            data: "data:image/png;base64,AAAA".into(),
            thumb: "data:image/png;base64,BBBB".into(),
        }];
        let video = OutVideo {
            name: "clip.mp4".into(),
            duration: 65.0,
            frames: vec![OutFrame { time: 3.0, data: "data:image/jpeg;base64,CCCC".into() }],
            thumb: "data:image/jpeg;base64,DDDD".into(),
        };
        let body = build_body(
            "deepseek-flash",
            &history,
            "这是什么？",
            &images,
            Some(&video),
            &[OutFile { name: "notes.txt".into(), text: "hello".into() }],
            6,
            "看看附件。",
        );
        assert_eq!(body["model"], "deepseek-flash");
        let messages = body["messages"].as_array().unwrap();
        assert_eq!(messages[0]["role"], "system");
        assert!(messages[0]["content"].as_str().unwrap().contains("not OpenIDEA's built-in assistant"));
        // system + 6 history + 1 user turn
        assert_eq!(messages.len(), 8);
        let content = messages.last().unwrap()["content"].as_array().unwrap();
        assert!(content.iter().any(|p| p["type"] == "image_url"));
        assert!(content.iter().any(|p| p["text"].as_str().unwrap_or("").contains("clip.mp4")));
        assert!(content.iter().any(|p| p["text"].as_str().unwrap_or("").contains("notes.txt")));
    }

    #[test]
    fn text_only_turns_use_a_string_content() {
        let body = build_body(
            "deepseek-flash",
            &[],
            "hello",
            &[],
            None,
            &[],
            20,
            "look",
        );
        let messages = body["messages"].as_array().unwrap();
        assert_eq!(messages.last().unwrap()["content"], "hello");
    }

    #[test]
    fn titles_are_short_and_have_a_fallback() {
        assert_eq!(title_from("  第一行\n第二行", false, false), "第一行");
        assert_eq!(title_from("", true, false), "图片对话");
        assert_eq!(title_from("", false, true), "视频对话");
        let long = "a".repeat(100);
        assert!(title_from(&long, false, false).chars().count() <= 43);
    }

    #[test]
    fn redacts_api_keys_from_error_text() {
        assert_eq!(redact_secrets("bad sk-test123"), "bad sk-***");
        assert_eq!(redact_secrets("header: Bearer sk-test-123"), "header: Bearer ***");
        assert_eq!(redact_secrets("plain error"), "plain error");
    }

    #[test]
    fn redacts_credentials_in_streamed_errors() {
        // Short synthetic token so scripts/audit-secrets.sh does not mistake
        // this test string for a real key; redaction matches any `sk-` prefix.
        let update = parse_sse(r#"{"error":{"message":"Incorrect API key provided: sk-review-SYNTH"}}"#);
        assert_eq!(update.error.as_deref(), Some("Incorrect API key provided: sk-***"));
    }

    #[test]
    fn keeps_text_attachment_content_in_follow_up_turns() {
        let files = [OutFile { name: "notes.txt".into(), text: "fn main() { println!(\"hi\"); }".into() }];

        // First turn: the outbound request carries the file contents.
        let first = build_body("deepseek-flash", &[], "看看这个文件", &[], None, &files, 20, "look");
        let first_text = first["messages"].as_array().unwrap().last().unwrap()["content"].as_str().unwrap();
        assert!(first_text.contains("fn main()"));

        // What `start_send` stores: short display text plus the outbound context.
        let history = vec![
            StoredMessage {
                role: "user".into(),
                text: "看看这个文件\n\n[Attached: notes.txt]".into(),
                context: user_text_with_files("看看这个文件", &files),
                ..StoredMessage::default()
            },
            StoredMessage { role: "assistant".into(), text: "好的。".into(), ..StoredMessage::default() },
        ];
        let second = build_body(
            "deepseek-flash",
            &history,
            "把那个文件里的代码原样贴出来",
            &[],
            None,
            &[],
            20,
            "look",
        );
        let second_messages = serde_json::to_string(&second["messages"]).unwrap();
        assert!(second_messages.contains("fn main()"));
        assert!(second_messages.contains("原样贴出来"));
    }

    #[test]
    fn formats_time_and_errors() {
        assert_eq!(format_time(65.0), "01:05");
        assert_eq!(error_from_body(r#"{"error":{"message":"bad key"}}"#), "bad key");
        assert_eq!(error_from_body(r#"{"error":{"message":"bad sk-test123"}}"#), "bad sk-***");
    }
}
