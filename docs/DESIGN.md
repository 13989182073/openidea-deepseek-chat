# DeepSeek 随手问 · 设计

## 目标

在 OpenIDEA 里提供一个**轻量、非 agent** 的 DeepSeek 对话面板：

- 文字、图片、视频抽帧、文本文件；
- 流式回复，首字尽快出现；
- 多套 API Key（个人 / 公司 / 其他）；
- 本地历史，可搜索、导出；
- 不碰项目文件、不跑命令、不索引代码。

## 非目标

- 不做 coding agent、工具调用、文件编辑。
- 不抓 DeepSeek 网页版 cookie，不做账号共享。
- 不做云端同步；历史只在本机。
- 不承诺视频原生理解；DeepSeek 官方 API 只接受图片。

## 入口

- `[[contributes.views]] id="chat"`，右侧 WebView，`web/index.html`。
- 状态栏 `DeepSeek`，命令 `DeepSeek: Open Chat`。
- 命令面板：Open / New / Open Web / Settings / API Keys。

## 组件

```
panel (web/index.html)
  ↕ openidea.postMessage / onMessage
Rust component (rust/src/lib.rs)
  ├─ storage: 历史、偏好
  ├─ secrets: API Key（宿主注入请求头）
  ├─ net: fetch_stream → SSE
  └─ views: post_view_message
```

### 页面 → 组件

| op | 作用 |
|---|---|
| `hello` | 拉取初始状态 |
| `send` | 发送文字 + 图片 + 视频帧 + 文本附件 |
| `poll` | 拉取当前流的增量 |
| `stop` | 停止当前流 |
| `new` / `open` / `delete` / `rename` / `export` / `clear` | 历史操作 |
| `pref` | 切换 profile / model |
| `test` | 用 `/models` 校验 Key |
| `settings` / `secrets` / `open-web` | 打开设置 / 网页版 |
| `copy` | 兜底复制 |

### 组件 → 页面

| op | 作用 |
|---|---|
| `state` | 完整状态（首次、打开历史、设置变化） |
| `conversations` | 历史索引变化 |
| `started` | 请求已建立，页面保留乐观消息 |
| `delta` / `thinking` | 流式增量 |
| `busy` | 开始/结束轮询 |
| `done` | 结束，带 usage |
| `error` / `need-key` / `toast` / `test` / `export` | 反馈 |

## 流式

1. 页面发 `send`。
2. 组件校验、构建 OpenAI 兼容请求，`fetch_stream` 等响应头。
3. 200 后把用户消息落库，回 `started`，开始 `EventStream`。
4. 页面每 ~70ms 发 `poll`；组件每次读取最多 80 个事件，推送 `delta`，返回。
5. 页面按 45ms 节流渲染 Markdown，避免整段重绘。
6. `[DONE]` / `finish_reason` / 错误 → 落库助手消息，回 `done`。

调用预算：视图消息按命令预算（5s）；`poll` 每次只做一小段，靠页面轮询续上，不阻塞。

## 数据

| key | 内容 |
|---|---|
| `deepseek.chat.v1.index` | `[{id,title,updated}]` |
| `deepseek.chat.v1.chat.<id>` | `{id,title,updated,messages[]}` |
| `deepseek.chat.v1.current` | 当前对话 id |
| `deepseek.chat.v1.prefs` | `{profile,model}` |

`StoredMessage = {role, text, images:[{name,thumb}], created}`。图片历史只存缩略图；当前轮的全图只在请求里出现，不落库。存储上限 64 MiB；写入失败时先丢缩略图，再丢最旧对话。

## Key 与 profile

manifest 声明三个 secret：

- `api-key-personal`
- `api-key-work`
- `api-key-other`

请求头使用 `Bearer {{secret:<name>}}`，由宿主替换；组件只做 `secret_is_set` 判断，读不到明文。面板顶部切换 profile，偏好写 storage。

## 视频

DeepSeek 官方 API 不支持 mp4。页面用 `<video>` + canvas：

- 最多 8 帧，均匀采样；
- 每帧最长边 960px，JPEG 0.8；
- 附上 `[frame at mm:ss]` 文本标签；
- 首帧生成 320px 缩略图存历史；
- 音轨不处理；需要语音时让用户先转文字。

## 文本

- 粘贴文本直接进 prompt。
- 文本文件最多 3 个，每个截断 20k 字符，总 prompt 截断 60k 字符。
- 历史里只记录文件名，不重复存全文。

## 安全与隐私

- 只申请 `net:api.deepseek.com`、`secrets`、`storage`，可选 `clipboard`。
- 页面是沙箱 WebView，无网络；所有请求由组件发起。
- Markdown 渲染先转义 HTML，链接只放行 http(s)。
- 不记录 Key、不打印 prompt、不发遥测。

## 测试

- `cargo test`：请求体、SSE 解析、标题、错误提取。
- 真机：Key 校验、流式、停止、历史、图片、视频抽帧、多窗口、语言切换。
