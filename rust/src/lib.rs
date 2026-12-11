//! DeepSeek Quick Ask — a lightweight multimodal chat panel for OpenIDEA.
//!
//! The panel is a web view (`plugin/web/index.html`). It talks to this
//! component with `openidea.postMessage`; the component keeps one DeepSeek
//! chat-completions stream open, answers the page's `poll` messages with the
//! deltas that arrived, and stores the visible conversation in plugin storage.
//!
//! There is no agent loop, no file editing and no project indexing.

mod protocol;

use std::cell::Cell;
use std::time::{SystemTime, UNIX_EPOCH};

use openidea_plugin::host;
use openidea_plugin::sse;
use openidea_plugin::views::{View, ViewEvent, Viewport, Views};
use openidea_plugin::{Error, Event, HttpRequest, Invocation, LogLevel, Plugin, register_plugin};
use serde::{Deserialize, Serialize};
use serde_json::{Value, json};

use protocol::{
    ChatIndexEntry, Conversation, OutFile, OutFrame, OutImage, OutVideo, StoredImage, StoredMessage, Usage,
    build_body, error_from_body, export_markdown, parse_sse, redact_secrets, title_from,
    user_text_with_files,
};

pub const VIEW: &str = "chat";

const INDEX_KEY: &str = "deepseek.chat.v1.index";
const CURRENT_KEY: &str = "deepseek.chat.v1.current";
const PREFS_KEY: &str = "deepseek.chat.v1.prefs";
const CHAT_PREFIX: &str = "deepseek.chat.v1.chat.";

const DEFAULT_MODEL: &str = "deepseek-flash";
const MODELS: [&str; 2] = ["deepseek-flash", "deepseek-v4-pro"];
const PROFILES: [&str; 3] = ["personal", "work", "other"];
const DEFAULT_HISTORY: usize = 50;
const MAX_IMAGES: usize = 4;
const MAX_FRAMES: usize = 8;
const MAX_FILES: usize = 3;
const MAX_PAYLOAD_BYTES: usize = 24 * 1024 * 1024;

thread_local! {
    static SEQ: Cell<u64> = const { Cell::new(0) };
}

/// Logging goes through redaction so a server error that echoes a key cannot
/// leave it in the host log.
fn warn(message: &str) {
    host::log(LogLevel::Warn, &redact_secrets(message));
}

fn now_ms() -> u64 {
    SystemTime::now().duration_since(UNIX_EPOCH).map(|d| d.as_millis() as u64).unwrap_or(0)
}

fn new_id() -> String {
    let seq = SEQ.with(|s| {
        let n = s.get().wrapping_add(1);
        s.set(n);
        n
    });
    format!("{:x}-{seq:x}", now_ms())
}

fn secret_name(profile: &str) -> &'static str {
    match profile {
        "work" => "api-key-work",
        "other" => "api-key-other",
        _ => "api-key-personal",
    }
}

fn zh() -> bool {
    host::locale().to_lowercase().starts_with("zh")
}

fn default_prompt() -> &'static str {
    if zh() { "请看看这些内容并回答。" } else { "Please look at the attached content and respond." }
}

#[derive(Clone, Debug, Serialize, Deserialize)]
struct Prefs {
    profile: String,
    model: String,
}

impl Default for Prefs {
    fn default() -> Self {
        Self { profile: "personal".into(), model: DEFAULT_MODEL.into() }
    }
}

#[derive(Default)]
struct ActiveStream {
    events: Option<sse::EventStream>,
    text: String,
    thinking: String,
    usage: Usage,
    stopped: bool,
    error_seen: bool,
}

#[derive(Default)]
pub struct Chat {
    stream: Option<ActiveStream>,
    /// A `fetch_stream` call is waiting for response headers. The page may
    /// already be polling; do not resync it to idle during this window.
    starting: bool,
    conversation: Conversation,
    prefs: Prefs,
    loaded: bool,
}

// ---------------------------------------------------------------------------
// Storage helpers

fn load_index() -> Vec<ChatIndexEntry> {
    let mut index = host::storage::get(INDEX_KEY)
        .ok()
        .flatten()
        .and_then(|raw| serde_json::from_str::<Vec<ChatIndexEntry>>(&raw).ok())
        .unwrap_or_default();
    sort_index(&mut index);
    index
}

fn sort_index(index: &mut [ChatIndexEntry]) {
    index.sort_by(|a, b| b.updated.cmp(&a.updated));
}

fn save_index(index: &[ChatIndexEntry]) {
    if let Ok(raw) = serde_json::to_string(index) {
        if let Err(error) = host::storage::set(INDEX_KEY, &raw) {
            warn(&format!("deepseek: saving chat index failed: {error}"));
        }
    }
}

fn load_chat(id: &str) -> Option<Conversation> {
    host::storage::get(&format!("{CHAT_PREFIX}{id}"))
        .ok()
        .flatten()
        .and_then(|raw| serde_json::from_str::<Conversation>(&raw).ok())
}

fn history_limit() -> usize {
    host::setting_number("historyLimit").map(|n| n as usize).unwrap_or(DEFAULT_HISTORY).clamp(5, 200)
}

fn max_context() -> usize {
    host::setting_number("maxContext").map(|n| n as usize).unwrap_or(20).clamp(2, 60)
}

/// Saves a conversation and refreshes the index. If storage is full, drops the
/// image thumbnails first; if that still fails, drops the oldest conversations.
fn save_chat(conversation: &Conversation) -> Result<(), Error> {
    let key = format!("{CHAT_PREFIX}{}", conversation.id);
    let limit = history_limit();
    let raw = serde_json::to_string(conversation).map_err(|e| Error::Failed(e.to_string()))?;
    if let Err(first) = host::storage::set(&key, &raw) {
        let mut lean = conversation.clone();
        for message in &mut lean.messages {
            message.images.clear();
        }
        let raw = serde_json::to_string(&lean).map_err(|e| Error::Failed(e.to_string()))?;
        if let Err(second) = host::storage::set(&key, &raw) {
            warn(&format!(
                "deepseek: saving chat failed ({first}; after dropping thumbnails: {second})"
            ));
            return Err(second);
        }
    }

    let mut index = load_index();
    index.retain(|entry| entry.id != conversation.id);
    index.push(ChatIndexEntry {
        id: conversation.id.clone(),
        title: conversation.title.clone(),
        updated: conversation.updated,
    });
    sort_index(&mut index);
    if index.len() > limit {
        for dropped in index.drain(limit..) {
            let _ = host::storage::delete(&format!("{CHAT_PREFIX}{}", dropped.id));
        }
    }
    save_index(&index);
    Ok(())
}

fn remove_chat(id: &str) {
    let _ = host::storage::delete(&format!("{CHAT_PREFIX}{id}"));
    let mut index = load_index();
    index.retain(|entry| entry.id != id);
    save_index(&index);
}

// ---------------------------------------------------------------------------
// State and view messages

impl Chat {
    fn ensure_loaded(&mut self) {
        if self.loaded {
            return;
        }
        self.loaded = true;
        self.prefs = load_prefs();
        self.conversation = host::storage::get(CURRENT_KEY)
            .ok()
            .flatten()
            .and_then(|id| load_chat(&id))
            .unwrap_or_default();
        if self.conversation.id.is_empty() {
            self.new_conversation();
        }
    }

    fn new_conversation(&mut self) {
        self.conversation = Conversation {
            id: new_id(),
            title: String::new(),
            updated: now_ms(),
            messages: Vec::new(),
        };
        let _ = host::storage::set(CURRENT_KEY, &self.conversation.id);
    }

    fn post(&self, value: Value) {
        if let Err(error) = host::post_view_message(VIEW, &value.to_string()) {
            warn(&format!("deepseek: post to chat view failed: {error}"));
        }
    }

    fn post_conversations(&self) {
        self.post(json!({ "op": "conversations", "items": load_index() }));
    }

    fn state(&self) -> Value {
        let mut secret = serde_json::Map::new();
        for profile in PROFILES {
            secret.insert(profile.to_string(), Value::Bool(host::secret_is_set(secret_name(profile))));
        }
        let busy = self.stream.is_some() || self.starting;
        json!({
            "op": "state",
            "version": env!("CARGO_PKG_VERSION"),
            "locale": host::locale(),
            "profile": self.prefs.profile,
            "model": self.prefs.model,
            "models": MODELS,
            "profiles": PROFILES,
            "secret": secret,
            "conversations": load_index(),
            "chat": self.conversation,
            "busy": busy,
            "partial": self.stream.as_ref().map(|s| s.text.clone()).unwrap_or_default(),
            "thinking": self.stream.as_ref().map(|s| s.thinking.clone()).unwrap_or_default(),
        })
    }

    fn send_state(&self) {
        self.post(self.state());
    }

    fn set_prefs(&mut self, msg: &Value) {
        if let Some(profile) = msg["profile"].as_str() {
            if PROFILES.contains(&profile) {
                self.prefs.profile = profile.to_string();
            }
        }
        if let Some(model) = msg["model"].as_str() {
            if MODELS.contains(&model) {
                self.prefs.model = model.to_string();
            }
        }
        if let Ok(raw) = serde_json::to_string(&self.prefs) {
            let _ = host::storage::set(PREFS_KEY, &raw);
        }
        self.send_state();
    }

    fn start_send(&mut self, msg: &Value) -> Result<(), Error> {
        self.ensure_loaded();
        if self.stream.is_some() {
            self.post(json!({ "op": "error", "message": "Still answering. Stop it first." }));
            return Ok(());
        }

        let text = msg["text"].as_str().unwrap_or("").trim().to_string();

        let mut images = Vec::new();
        let mut payload_bytes = 0usize;
        if let Some(items) = msg["images"].as_array() {
            for item in items.iter().take(MAX_IMAGES) {
                let data = item["data"].as_str().unwrap_or("");
                if !data.starts_with("data:image/") {
                    continue;
                }
                let thumb = item["thumb"].as_str().unwrap_or("");
                payload_bytes += data.len() + thumb.len();
                images.push(OutImage {
                    name: item["name"].as_str().unwrap_or("image").chars().take(60).collect(),
                    data: data.to_string(),
                    thumb: if thumb.starts_with("data:image/") { thumb.to_string() } else { String::new() },
                });
            }
        }

        let mut video = None;
        if let Some(v) = msg.get("video").filter(|v| v.is_object()) {
            let mut frames = Vec::new();
            if let Some(items) = v["frames"].as_array() {
                for frame in items.iter().take(MAX_FRAMES) {
                    let data = frame["data"].as_str().unwrap_or("");
                    if !data.starts_with("data:image/") {
                        continue;
                    }
                    payload_bytes += data.len();
                    frames.push(OutFrame {
                        time: frame["time"].as_f64().unwrap_or(0.0),
                        data: data.to_string(),
                    });
                }
            }
            if !frames.is_empty() {
                let thumb = v["thumb"].as_str().unwrap_or("");
                payload_bytes += thumb.len();
                video = Some(OutVideo {
                    name: v["name"].as_str().unwrap_or("video").chars().take(60).collect(),
                    duration: v["duration"].as_f64().unwrap_or(0.0),
                    frames,
                    thumb: if thumb.starts_with("data:image/") { thumb.to_string() } else { String::new() },
                });
            }
        }

        let mut files = Vec::new();
        if let Some(items) = msg["files"].as_array() {
            for item in items.iter().take(MAX_FILES) {
                let body = item["text"].as_str().unwrap_or("");
                if body.is_empty() {
                    continue;
                }
                let body: String = body.chars().take(20_000).collect();
                payload_bytes += body.len();
                files.push(OutFile {
                    name: item["name"].as_str().unwrap_or("text").chars().take(80).collect(),
                    text: body,
                });
            }
        }

        if text.is_empty() && images.is_empty() && video.is_none() && files.is_empty() {
            self.post(json!({ "op": "error", "message": "Type something or attach an image, video or text file." }));
            return Ok(());
        }
        if payload_bytes > MAX_PAYLOAD_BYTES {
            self.post(json!({
                "op": "error",
                "message": format!("Attachments are too large ({} MB). Limit the images or use a shorter video.", payload_bytes / 1024 / 1024)
            }));
            return Ok(());
        }

        if !host::secret_is_set(secret_name(&self.prefs.profile)) {
            self.post(json!({ "op": "need-key", "profile": self.prefs.profile }));
            self.post(json!({ "op": "error", "message": "No API key for this profile. Add one in Settings › Plugins › DeepSeek." }));
            return Ok(());
        }

        let body = build_body(
            &self.prefs.model,
            &self.conversation.messages,
            &text,
            &images,
            video.as_ref(),
            &files,
            max_context(),
            default_prompt(),
        );

        let mut stored = StoredMessage {
            role: "user".into(),
            text: text.clone(),
            // Keep the bounded attachment contents for follow-up turns; the
            // visible text still shows only a short attachment label.
            context: if files.is_empty() { String::new() } else { user_text_with_files(&text, &files) },
            images: Vec::new(),
            created: now_ms(),
        };
        for image in &images {
            stored.images.push(StoredImage { name: image.name.clone(), thumb: image.thumb.clone() });
        }
        if let Some(v) = &video {
            stored.images.push(StoredImage { name: v.name.clone(), thumb: v.thumb.clone() });
        }
        if !files.is_empty() {
            let names: Vec<&str> = files.iter().map(|f| f.name.as_str()).collect();
            if !stored.text.is_empty() {
                stored.text.push_str("\n\n");
            }
            stored.text.push_str(&format!("[Attached: {}]", names.join(", ")));
        }

        self.starting = true;
        let request = HttpRequest::post("https://api.deepseek.com/chat/completions", body.to_string().into_bytes())
            .header("Content-Type", "application/json")
            .header("Accept", "text/event-stream")
            .header(
                "Authorization",
                &format!("Bearer {{{{secret:{}}}}}", secret_name(&self.prefs.profile)),
            );

        match host::fetch_stream(&request) {
            Ok(stream) => {
                let status = stream.status();
                if status != 200 {
                    let mut body = Vec::new();
                    for _ in 0..4 {
                        match stream.read(64 * 1024, 0) {
                            Ok(chunk) => {
                                body.extend_from_slice(&chunk.bytes);
                                if chunk.done || body.len() > 256 * 1024 {
                                    break;
                                }
                            }
                            Err(_) => break,
                        }
                    }
                    let text = String::from_utf8_lossy(&body);
                    let message = error_from_body(&text);
                    self.post(json!({
                        "op": "error",
                        "message": format!("DeepSeek HTTP {status}: {message}"),
                        "code": status
                    }));
                    self.starting = false;
                    self.post(json!({ "op": "idle" }));
                    return Ok(());
                }

                // The stream is live: commit the user's turn and tell the page to keep it.
                if self.conversation.title.is_empty() {
                    self.conversation.title = title_from(&text, !images.is_empty(), video.is_some());
                }
                self.conversation.messages.push(stored);
                self.conversation.updated = now_ms();
                if let Err(error) = save_chat(&self.conversation) {
                    warn(&format!("deepseek: saving user turn failed: {error}"));
                }
                self.post_conversations();
                self.post(json!({ "op": "started" }));

                self.stream = Some(ActiveStream {
                    events: Some(stream.events()),
                    ..ActiveStream::default()
                });
                self.starting = false;
                host::log(LogLevel::Info, "deepseek: stream started");
                self.post(json!({ "op": "busy", "value": true }));
            }
            Err(error) => {
                self.starting = false;
                self.post(json!({ "op": "error", "message": friendly_request_error(&error) }));
                self.post(json!({ "op": "idle" }));
            }
        }
        Ok(())
    }

    fn poll_stream(&mut self) {
        let Some(mut active) = self.stream.take() else {
            if self.starting {
                return;
            }
            // A reload, a dropped stream or a lost `done` leaves the page busy.
            // Send the authoritative state so it can leave the stop state.
            host::log(LogLevel::Info, "deepseek: poll found no stream; resyncing the page");
            self.post(self.state());
            return;
        };

        let mut updates: Vec<Value> = Vec::new();
        let mut finished = false;
        let mut count = 0;

        while count < 80 {
            let Some(events) = active.events.as_mut() else {
                finished = true;
                break;
            };
            match events.next(0) {
                Ok(Some(event)) => {
                    count += 1;
                    if consume_event(&mut active, event, &mut updates) {
                        finished = true;
                        break;
                    }
                }
                Ok(None) => {
                    if events.is_done() {
                        finished = true;
                        break;
                    }
                    match events.next(30) {
                        Ok(Some(event)) => {
                            count += 1;
                            if consume_event(&mut active, event, &mut updates) {
                                finished = true;
                                break;
                            }
                        }
                        Ok(None) => {
                            if events.is_done() {
                                finished = true;
                            }
                            break;
                        }
                        Err(error) => {
                            active.error_seen = true;
                            updates.push(json!({ "op": "error", "message": friendly_stream_error(&error) }));
                            finished = true;
                            break;
                        }
                    }
                }
                Err(error) => {
                    active.error_seen = true;
                    updates.push(json!({ "op": "error", "message": friendly_stream_error(&error) }));
                    finished = true;
                    break;
                }
            }
        }

        for update in updates {
            self.post(update);
        }

        if finished {
            self.finish_stream(active);
        } else {
            self.stream = Some(active);
            self.post(json!({ "op": "busy", "value": true }));
        }
    }

    fn finish_stream(&mut self, active: ActiveStream) {
        let text = active.text.trim().to_string();
        if !text.is_empty() {
            self.conversation.messages.push(StoredMessage {
                role: "assistant".into(),
                text: text.clone(),
                context: String::new(),
                images: Vec::new(),
                created: now_ms(),
            });
            self.conversation.updated = now_ms();
            if let Err(error) = save_chat(&self.conversation) {
                warn(&format!("deepseek: saving answer failed: {error}"));
            }
            self.post_conversations();
        } else if !active.stopped && !active.error_seen {
            self.post(json!({ "op": "error", "message": "DeepSeek returned no content." }));
        }
        self.stream = None;
        self.starting = false;
        host::log(
            LogLevel::Info,
            &format!("deepseek: stream done chars={} stopped={}", text.chars().count(), active.stopped),
        );
        self.post(json!({
            "op": "done",
            "text": text,
            "stopped": active.stopped,
            "usage": { "input": active.usage.input, "output": active.usage.output }
        }));
    }

    fn stop_stream(&mut self) {
        if let Some(mut active) = self.stream.take() {
            active.stopped = true;
            self.finish_stream(active);
        } else {
            self.starting = false;
            self.post(json!({ "op": "idle" }));
        }
    }

    fn new_chat(&mut self) {
        self.ensure_loaded();
        self.stop_stream();
        self.new_conversation();
        self.send_state();
    }

    fn open_chat(&mut self, id: &str) {
        self.ensure_loaded();
        if id == self.conversation.id {
            self.send_state();
            return;
        }
        let Some(conversation) = load_chat(id) else {
            self.post(json!({ "op": "error", "message": "That conversation no longer exists." }));
            return;
        };
        self.stop_stream();
        self.conversation = conversation;
        let _ = host::storage::set(CURRENT_KEY, &self.conversation.id);
        self.send_state();
    }

    fn delete_chat(&mut self, id: &str) {
        if id.is_empty() {
            return;
        }
        if id == self.conversation.id {
            self.stop_stream();
            remove_chat(id);
            self.new_conversation();
            self.send_state();
        } else {
            remove_chat(id);
            self.post_conversations();
        }
    }

    fn rename_chat(&mut self, id: &str, title: &str) {
        let title: String = title.trim().chars().take(60).collect();
        if title.is_empty() {
            return;
        }
        if id == self.conversation.id {
            self.conversation.title = title;
            self.conversation.updated = now_ms();
            if let Err(error) = save_chat(&self.conversation) {
                warn(&format!("deepseek: renaming chat failed: {error}"));
            }
            self.send_state();
        } else if let Some(mut conversation) = load_chat(id) {
            conversation.title = title;
            conversation.updated = now_ms();
            if let Err(error) = save_chat(&conversation) {
                warn(&format!("deepseek: renaming chat failed: {error}"));
            }
            self.post_conversations();
        }
    }

    fn export_chat(&self, id: &str) {
        let conversation = if id == self.conversation.id { Some(self.conversation.clone()) } else { load_chat(id) };
        let Some(conversation) = conversation else {
            self.post(json!({ "op": "error", "message": "That conversation no longer exists." }));
            return;
        };
        let name = if conversation.title.is_empty() { "deepseek-chat".to_string() } else { conversation.title.clone() };
        self.post(json!({
            "op": "export",
            "name": format!("{}.md", name.chars().take(60).collect::<String>()),
            "markdown": export_markdown(&conversation)
        }));
    }

    fn clear_history(&mut self) {
        self.stop_stream();
        for entry in load_index() {
            let _ = host::storage::delete(&format!("{CHAT_PREFIX}{}", entry.id));
        }
        save_index(&[]);
        self.new_conversation();
        self.send_state();
    }

    fn test_key(&self) {
        if !host::secret_is_set(secret_name(&self.prefs.profile)) {
            self.post(json!({ "op": "test", "ok": false, "message": "No API key for this profile." }));
            return;
        }
        let request = HttpRequest::get("https://api.deepseek.com/models")
            .header("Accept", "application/json")
            .header(
                "Authorization",
                &format!("Bearer {{{{secret:{}}}}}", secret_name(&self.prefs.profile)),
            );
        match host::fetch(&request) {
            Ok(response) if response.status == 200 => {
                self.post(json!({ "op": "test", "ok": true, "message": "Key works." }));
            }
            Ok(response) => {
                let body = String::from_utf8_lossy(&response.body);
                self.post(json!({
                    "op": "test",
                    "ok": false,
                    "message": format!("HTTP {}: {}", response.status, error_from_body(&body))
                }));
            }
            Err(error) => {
                self.post(json!({ "op": "test", "ok": false, "message": friendly_request_error(&error) }));
            }
        }
    }

    fn on_message(&mut self, raw: &str, _ctx: &Invocation) -> Result<(), Error> {
        let msg: Value = serde_json::from_str(raw).map_err(|e| Error::Invalid(format!("bad message: {e}")))?;
        self.ensure_loaded();
        match msg["op"].as_str().unwrap_or("") {
            "hello" => self.send_state(),
            "send" => return self.start_send(&msg),
            "poll" => self.poll_stream(),
            "stop" => self.stop_stream(),
            "new" => self.new_chat(),
            "open" => self.open_chat(msg["id"].as_str().unwrap_or("")),
            "delete" => self.delete_chat(msg["id"].as_str().unwrap_or("")),
            "rename" => self.rename_chat(msg["id"].as_str().unwrap_or(""), msg["title"].as_str().unwrap_or("")),
            "export" => self.export_chat(msg["id"].as_str().unwrap_or("")),
            "pref" => self.set_prefs(&msg),
            "test" => self.test_key(),
            "clear" => self.clear_history(),
            "open-web" => {
                if let Err(error) = host::open_url("https://chat.deepseek.com") {
                    self.post(json!({ "op": "error", "message": format!("Could not open the browser: {error}") }));
                }
            }
            "settings" => {
                if let Err(error) = host::open_settings(Some("general")) {
                    self.post(json!({ "op": "error", "message": format!("Could not open Settings: {error}") }));
                }
            }
            "secrets" => {
                if let Err(error) = host::open_settings(None) {
                    self.post(json!({ "op": "error", "message": format!("Could not open Settings: {error}") }));
                }
            }
            "copy" => {
                if let Some(text) = msg["text"].as_str() {
                    let _ = host::copy_to_clipboard(text);
                }
            }
            other => {
                self.post(json!({ "op": "error", "message": format!("Unknown message: {other}") }));
            }
        }
        Ok(())
    }
}

fn consume_event(active: &mut ActiveStream, event: sse::Event, updates: &mut Vec<Value>) -> bool {
    let update = parse_sse(&event.data);
    if update.done {
        return true;
    }
    if let Some(error) = update.error {
        active.error_seen = true;
        updates.push(json!({ "op": "error", "message": error }));
        return true;
    }
    if let Some(delta) = update.delta {
        active.text.push_str(&delta);
        updates.push(json!({ "op": "delta", "text": delta }));
    }
    if let Some(reasoning) = update.reasoning {
        active.thinking.push_str(&reasoning);
        updates.push(json!({ "op": "thinking", "text": reasoning }));
    }
    if let Some(usage) = update.usage {
        active.usage = usage;
    }
    false
}

fn friendly_request_error(error: &Error) -> String {
    redact_secrets(&match error {
        Error::Denied(reason) => format!(
            "Network permission denied ({reason}). Allow net:api.deepseek.com in Settings › Plugins › DeepSeek."
        ),
        Error::Cancelled => "The request was cancelled.".into(),
        other => format!("Could not reach DeepSeek: {other}"),
    })
}

fn friendly_stream_error(error: &Error) -> String {
    redact_secrets(&match error {
        Error::Cancelled => "The stream was cancelled.".into(),
        other => format!("The DeepSeek stream failed: {other}"),
    })
}

fn load_prefs() -> Prefs {
    let stored = host::storage::get(PREFS_KEY)
        .ok()
        .flatten()
        .and_then(|raw| serde_json::from_str::<Prefs>(&raw).ok());
    let mut prefs = stored.unwrap_or_else(|| Prefs {
        profile: host::setting_string("profile").unwrap_or_else(|| "personal".into()),
        model: host::setting_string("model").unwrap_or_else(|| DEFAULT_MODEL.into()),
    });
    if !PROFILES.contains(&prefs.profile.as_str()) {
        prefs.profile = "personal".into();
    }
    if !MODELS.contains(&prefs.model.as_str()) {
        prefs.model = DEFAULT_MODEL.into();
    }
    prefs
}

// ---------------------------------------------------------------------------
// Plugin and view

impl Plugin for Chat {
    fn run_command(&mut self, id: &str, _ctx: &Invocation, _arg: Option<&str>) -> Result<Option<String>, Error> {
        self.ensure_loaded();
        match id {
            "open" => host::reveal_view(VIEW)?,
            "new-chat" => {
                self.new_chat();
                host::reveal_view(VIEW)?;
            }
            "open-web" => host::open_url("https://chat.deepseek.com")?,
            "settings" => host::open_settings(Some("general"))?,
            "secrets" => host::open_settings(None)?,
            other => return Err(Error::NotFound(format!("command {other}"))),
        }
        Ok(None)
    }

    fn handle_events(&mut self, events: &[Event], _ctx: &Invocation) {
        for event in events {
            if let Event::Other { kind, .. } = event {
                if kind == "settings-changed" {
                    self.ensure_loaded();
                    if let Some(profile) = host::setting_string("profile").filter(|p| PROFILES.contains(&p.as_str())) {
                        self.prefs.profile = profile;
                    }
                    if let Some(model) = host::setting_string("model").filter(|m| MODELS.contains(&m.as_str())) {
                        self.prefs.model = model;
                    }
                    if let Ok(raw) = serde_json::to_string(&self.prefs) {
                        let _ = host::storage::set(PREFS_KEY, &raw);
                    }
                    self.send_state();
                }
            }
        }
    }
}

impl Views for Chat {
    fn render(&mut self, view: &str, _viewport: Option<Viewport>, _ctx: &Invocation) -> Result<View, Error> {
        if view != VIEW {
            return Err(Error::NotFound(view.into()));
        }
        Ok(View::message("DeepSeek Quick Ask is shown by the plugin's web page."))
    }

    fn handle(&mut self, view: &str, event: ViewEvent, ctx: &Invocation) -> Result<(), Error> {
        if view != VIEW {
            return Err(Error::NotFound(view.into()));
        }
        if let ViewEvent::Message(message) = event {
            self.on_message(&message, ctx)?;
        }
        Ok(())
    }
}

register_plugin!(Chat, views);

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn profile_secret_names_are_stable() {
        assert_eq!(secret_name("personal"), "api-key-personal");
        assert_eq!(secret_name("work"), "api-key-work");
        assert_eq!(secret_name("other"), "api-key-other");
        assert_eq!(secret_name("unknown"), "api-key-personal");
    }

    #[test]
    fn new_ids_are_unique() {
        let a = new_id();
        let b = new_id();
        assert_ne!(a, b);
    }
}
