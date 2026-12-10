A lightweight DeepSeek chat panel on the right side of OpenIDEA: ask with text, images or sampled video frames, watch the answer stream in, and keep the history locally.

**Where to find it**: it does not add a left sidebar. The entry is the **right-side tool window** (DeepSeek icon) and the **status bar at the bottom right**; you can also run `DeepSeek: Open Chat` from the command palette. Settings: `Settings › Plugins › DeepSeek`.

**How to use it**

1. Open `Settings › Plugins › DeepSeek` and add up to three API keys under Secrets: Personal / Work / Other. Keys live in the OS keychain; the plugin never reads them.
2. Pick a profile and a model in the panel header. `deepseek-flash` accepts images; `deepseek-v4-pro` is for harder text questions.
3. Type a question, paste a screenshot, or drop a video or text file. Videos are sampled into 8 frames and sent as images; this is not native video understanding.
4. Answers stream in and can be stopped. History stays local and can be searched, renamed, deleted and exported as Markdown.

**What it does**

- Images: screenshots, errors, tables and UI shots, pasted or dropped.
- Video: 8 sampled frames, audio is not transcribed; good for UI flows and screen recordings.
- Text: pasted text, or txt / md / json / logs / code files.
- Separate keys: Personal / Work / Other, switched per chat, so a company key never answers a personal question.
- Local history: 50 chats by default (adjustable); only thumbnails are kept for old images.
- Streaming answers instead of waiting for the whole reply.

**What it does not do**

- No agent loop: it does not edit files, run commands or index your project.
- It does not scrape the DeepSeek web session or share accounts; it uses your own API key.
- The plugin is free; model usage is billed by DeepSeek against your API key, separate from the free web quota.
- Not an official DeepSeek product.

**Privacy**

- Only `api.deepseek.com` is contacted; no telemetry, ads or third-party requests.
- Chats live in local plugin storage; old image attachments are thumbnails only.
- The IDE injects the API key into the request header; plugin code never sees it, stores it, logs it or sends it to the page.

Feedback: https://github.com/13989182073/openidea-deepseek-chat/issues · luck-one@qq.com

Search keywords: DeepSeek, AI chat, AI assistant, screenshot Q&A, image understanding, vision, video frames, OCR, translation, explain error, local history, streaming, lightweight, no Harness, no agent, API key, personal key, work key, IDE chat, desktop AI, bilingual UI.

---

**中文概览**

OpenIDEA 右侧的轻量 DeepSeek 对话面板：文字、图片、视频抽帧一次问清，回复流式出现，历史留在本地。入口在右侧工具窗口和右下角状态栏，没有左侧边栏。插件免费，模型费用由 DeepSeek 按你的 API Key 收取；不是 agent，不改代码、不跑命令。

搜索关键词：DeepSeek、AI 聊天、截图问答、图片理解、视频抽帧、文本问答、本地历史、流式回复、轻量、API Key。
