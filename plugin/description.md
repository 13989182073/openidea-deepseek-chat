OpenIDEA 右侧的轻量 DeepSeek 对话面板：文字、图片、视频抽帧一次问清，回复流式出现，历史留在本地。

**在哪里找到它**：安装后不会出现在左侧边栏。入口是**右侧工具窗口**（DeepSeek 图标）和**右下角状态栏**；也可以在命令面板搜索 `DeepSeek: Open Chat`。设置入口：`设置 › 插件 › DeepSeek`。

**怎么用**

1. 打开 `设置 › 插件 › DeepSeek`，在 Secrets 里填好 Personal / Work / Other 三套 API Key。Key 保存在系统钥匙串，插件本身读不到明文。
2. 在面板顶部选配置和模型：`deepseek-flash` 支持图片，`deepseek-v4-pro` 适合更复杂的文字问题。
3. 输入问题；可以粘贴截图、拖入视频或文本文件。视频会抽取 8 帧作为图片发送，不是原生视频理解。
4. 回复流式显示，可以随时停止。历史保存在本地，可搜索、重命名、删除、导出 Markdown。

**能做什么**

- 图片：截图、报错、表格、界面图，直接粘贴或拖入。
- 视频：抽 8 帧（不处理音轨），适合看操作过程、界面变化。
- 文本：粘贴文字，或附加 txt / md / json / 日志 / 代码等文本文件。
- 多套 Key：个人 / 公司 / 其他，按会话切换，不混用额度。
- 本地历史：最多 50 条（可调），图片历史只保留缩略图。
- 流式回复：边收边显示，不整段等待。

**不做什么**

- 不是 agent：不改代码、不跑命令、不索引项目。
- 不抓网页版 cookie，不共享账号；只使用你自己的 API Key。
- 插件本身免费；模型费用由 DeepSeek 按你的 API Key 收取，和网页版免费额度是两套东西。
- 不是 DeepSeek 官方产品。

**隐私**

- 只连接 `api.deepseek.com`；没有遥测、没有广告、没有第三方请求。
- 对话只保存在本机插件存储；图片历史只留缩略图。
- API Key 由 IDE 注入请求头，插件代码读不到明文；插件不保存、不记录、不下发 Key。

反馈：https://github.com/13989182073/openidea-deepseek-chat/issues · luck-one@qq.com

搜索关键词：DeepSeek、AI 聊天、AI 对话、AI 助手、截图问答、图片理解、看图、视频抽帧、视频问答、文本问答、OCR、翻译、解释报错、本地历史、流式回复、轻量客户端、不用 Harness、不用豆包、API Key、个人 Key、公司 Key、开发工具、IDE 聊天、桌面 AI、中英文界面。

---

**English**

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
- The IDE injects the API key into the request header; plugin code never sees it.

Feedback: https://github.com/13989182073/openidea-deepseek-chat/issues · luck-one@qq.com

Search keywords: DeepSeek, AI chat, AI assistant, screenshot Q&A, image understanding, vision, video frames, OCR, translation, explain error, local history, streaming, lightweight, no Harness, no agent, API key, personal key, work key, IDE chat, desktop AI, bilingual UI.
