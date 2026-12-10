# DeepSeek 随手问 · OpenIDEA 插件

在 OpenIDEA 右侧随手问 DeepSeek：文字、截图、视频抽帧一次问清，回复流式出现，历史留在本地。

- 插件 id：`luckone.deepseek-chat`
- 版本：`1.0.1`
- 许可证：Apache-2.0
- 不是 DeepSeek 官方产品；插件免费，模型费用由 DeepSeek 按你的 API Key 收取。

![界面示意](docs/images/panel.png)

*界面示意：WebView 演示页（非 IDE 真机截图），实际主题跟随 IDE。*

窄窗口：360px 下历史栏自动收起为抽屉，头部换成两行，消息和输入框自适应。

![窄窗口界面示意](docs/images/panel-narrow.png)

## 入口

安装后**没有左侧边栏**。入口有三处：

1. **右侧工具窗口**：DeepSeek 图标；
2. **右下角状态栏**：`DeepSeek`；
3. **命令面板**：`DeepSeek: Open Chat` / `DeepSeek: New Chat`。

设置：`设置 › 插件 › DeepSeek`。API Key 在 `设置 › 插件 › DeepSeek › Secrets` 里填写。

## 功能

- **图片问答**：粘贴截图、报错、表格、界面图。
- **视频抽帧**：拖入 mp4 / mov 等视频，本地抽取 8 帧后作为图片发送；不处理音轨，不是原生视频理解。
- **文本附件**：粘贴文字，或附加 txt / md / json / 日志 / 代码文件。
- **流式回复**：边收边显示，随时停止。
- **多套 API Key**：个人 / 公司 / 其他，按会话切换，不混用额度。
- **本地历史**：搜索、重命名、删除、导出 Markdown；默认保留 50 条，可在设置里调整。
- **中英文界面**：跟随 IDE 语言。

## 安装

从 OpenIDEA 市场安装，或：

```bash
openidea-plugin check .
openidea-plugin link .
```

然后在 `设置 › 插件` 里启用。

## 配置 API Key

1. 打开 `设置 › 插件 › DeepSeek`。
2. 在 Secrets 里填写 `Personal API key`、`Work API key`、`Other API key` 中你需要的项。
3. 在面板顶部选择对应配置；顶部圆点变绿表示 Key 已保存。
4. 点面板里的「Test」可以验证 Key 是否可用。

Key 存在系统钥匙串里，插件代码读不到明文。DeepSeek 的 API Key 在 <https://platform.deepseek.com> 创建。

> 网页版的免费额度和 API Key 的计费是两套东西。这个插件走 API，按 token 计费；插件本身不收费。

## 权限

安装时只会申请：

| 能力 | 用途 |
|---|---|
| `net:api.deepseek.com` | 发送对话并接收流式回复 |
| `secrets` | 把 API Key 存进系统钥匙串，插件本身读不到 |
| `storage` | 保存本地历史和模型/配置选择 |
| `clipboard`（可选） | 沙箱页面不能复制时，由插件复制代码块 |

没有网络之外的请求，没有遥测，没有广告。

## API Key 与审计（重要）

**插件不读取、不保存、不记录 API Key。**

- Key 在 `设置 › 插件 › DeepSeek › Secrets` 输入，由 IDE 存进系统钥匙串；
- 插件只调用 `secret_is_set` 判断有没有 Key，拿不到明文；
- 请求头是 `Authorization: Bearer {{secret:api-key-...}}`，由宿主在发请求时替换；
- 插件 `storage` 只存对话、缩略图、profile/model；
- WebView 没有 Key 输入框，只收到 `secret: true/false`；
- 错误信息会把 `sk-...` / `Bearer ...` 脱敏后再显示或写日志；
- 发布前运行 `bash scripts/audit-secrets.sh`。

细节见 [`docs/SECURITY.md`](docs/SECURITY.md)。

## 限制

- 不是 agent：不改代码、不跑命令、不索引项目。
- DeepSeek 官方 API 没有原生视频输入；视频是抽帧后当图片发。
- 视频里的语音不转写；需要语音内容时请先转成文字。
- 历史里的图片只保留缩略图，重新打开旧对话时不会重新上传原图。
- 不抓网页版 cookie，不共享账号；只用你自己的 Key。

## 开发

```bash
bash build.sh          # cargo test + wasm32-wasip2 构建 + 复制到 plugin/dist
bash ship.sh "feat: ..."  # 构建、测试、提交、推 GitHub main + master
```

发布：

1. 更新 `plugin/plugin.toml` 的 `version` / `change-notes`；
2. `git tag vX.Y.Z && git push origin vX.Y.Z`；
3. GitHub Actions 用 `PUBLISHER_KEY` 签名打包并创建 Release；
4. 向 `l0ng-ai/openidea-plugins` 提 PR 追加 `plugins/luckone.deepseek-chat.toml`。

## English overview

A lightweight DeepSeek chat panel for OpenIDEA. Ask with text, screenshots or sampled video frames; answers stream in; history stays local.

- Right-side tool window + status bar entry, no left sidebar.
- Up to three API key profiles (Personal / Work / Other), stored in the OS keychain.
- Images, 8-frame video sampling, text files, streaming Markdown, local history and export.
- No agent loop, no file editing, no project indexing, no telemetry.
- The plugin is free; model usage is billed by DeepSeek against your API key.

Feedback: <https://github.com/13989182073/openidea-deepseek-chat/issues> · luck-one@qq.com

搜索关键词：DeepSeek、AI 聊天、AI 对话、AI 助手、截图问答、图片理解、看图、视频抽帧、视频问答、文本问答、OCR、翻译、解释报错、本地历史、流式回复、轻量客户端、不用 Harness、不用豆包、API Key、个人 Key、公司 Key、IDE 聊天、桌面 AI、中英文界面。

Search keywords: DeepSeek, AI chat, AI assistant, screenshot Q&A, image understanding, vision, video frames, OCR, translation, explain error, local history, streaming, lightweight, no Harness, no agent, API key, IDE chat, desktop AI, bilingual UI.
