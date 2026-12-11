# CLAUDE.md

本项目规范以 `AGENTS.md` 为唯一来源。

@AGENTS.md

## 快速提示

- 构建/测试：`bash build.sh`
- 改完必须 `bash ship.sh "<提交信息>"`（构建、测试、提交、推 GitHub 的 main 和 master）。
- **发版/上架全程 AI 操作**（`AGENTS.md` §六）：打 tag、等签名包、校验 SHA-256、更新登记仓库 PR 并盯到合并；用户只需发版前确认一次，不要要求用户手动点网页。
- **只用 GitHub，不接 Gitee。**
- 右侧 WebView 聊天面板；不加 agent、文件编辑、项目索引。
- 网络只连 `net:api.deepseek.com`；Key 走 `secrets` + `{{secret:...}}`。
- 流式用 `fetch_stream` + 页面 `poll`；不要阻塞视图调用。
- 视频是 WebView 抽 8 帧当图片发，不是原生视频理解。
- Key 只走 secrets：禁止 secret_set/落盘/日志/下发 WebView；发布前跑 `bash scripts/audit-secrets.sh`。
- 面板 UI 在 `plugin/web/index.html`，无外部 CDN。
