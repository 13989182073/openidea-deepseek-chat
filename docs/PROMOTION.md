# 推广清单

## 一句话定位

**不用装 Harness、不用开豆包，在 OpenIDEA 右侧随手问 DeepSeek：截图、视频抽帧、文本附件，流式回复，历史留在本地。**

目标用户：

- 已经在 OpenIDEA 里长时间写代码、手上有 DeepSeek API Key 的开发者；
- 需要问一些非技术问题（报错截图、文案、翻译、表格、设计图）但不想切应用的人；
- 公司 Key 和个人问题不想混用的人。

差异点：

- 右侧面板 + 状态栏入口，零切换；
- 图片/视频抽帧/文本一次问清；
- 多套 Key，个人/公司分开；
- 本地历史 + Markdown 导出；
- 轻量插件，不装 Electron/CLI。

## 搜索关键词

**中文**：DeepSeek、AI 聊天、AI 对话、AI 助手、截图问答、图片理解、看图、视频抽帧、视频问答、文本问答、OCR、翻译、解释报错、本地历史、流式回复、轻量客户端、不用 Harness、不用豆包、API Key、个人 Key、公司 Key、开发工具、IDE 聊天、桌面 AI、中英文界面。

**English**：DeepSeek, AI chat, AI assistant, screenshot Q&A, image understanding, vision, video frames, OCR, translation, explain error, local history, streaming, lightweight, no Harness, no agent, API key, personal key, work key, IDE chat, desktop AI, bilingual UI.

这些词已经在 `plugin/description.md`、`plugin/description.en.md` 和 manifest 的 `description` 里自然出现。

## 截图 / GIF 计划

1. **主界面**：右侧面板 + 一张截图 + 流式回复。
2. **入口**：右侧工具窗口图标、状态栏、命令面板三处。
3. **设置**：三个 Key 的 Secrets 页面。
4. **历史**：列表、搜索、导出。
5. **GIF（15–25 秒）**：打开面板 → 粘贴截图 → 提问 → 流式回答 → 切到历史 → 打开网页版按钮。

如果暂时没有真机截图，图注必须写「界面示意」，不能冒充真机。

## 渠道

- OpenIDEA 社区：`l0ng-ai/openidea-plugins` 提 PR 登记；
- OpenIDEA Discussions / GitHub Issues；
- V2EX、掘金、少数派、知乎、小红书、B 站；
- 英文：X、Reddit（r/IDEs、r/programming 视规则）、Hacker News（Show HN）。

## 隐私 / 免责

- 插件只连 `api.deepseek.com`，无遥测。
- 不是 DeepSeek 官方产品，不是 agent。
- 插件免费；模型费用由 DeepSeek 按用户 API Key 收取，和网页版免费额度不是一回事。
- 视频是抽帧，不是原生视频理解；不处理音轨。
- 不是医疗、法律或财务建议。

## 跟踪

- GitHub Releases 下载量；
- OpenIDEA 市场下载量（`index.json` 的 `downloads`）；
- Issue 关键词：Key 配置、流式、视频抽帧、历史、中文/英文；
- 每次发布记录版本、日期、主要变化。
