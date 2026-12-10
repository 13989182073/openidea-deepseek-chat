# DeepSeek 随手问

OpenIDEA 右侧的轻量 DeepSeek 对话面板。文字、截图、视频抽帧、文本文件；流式回复；历史留在本地。

## 入口

- 右侧工具窗口：DeepSeek 图标
- 右下角状态栏：DeepSeek
- 命令面板：`DeepSeek: Open Chat`、`DeepSeek: New Chat`

没有左侧边栏。设置：`设置 › 插件 › DeepSeek`。

## 第一次使用

1. `设置 › 插件 › DeepSeek › Secrets`，填 Personal / Work / Other 中你要用的 API Key。
2. 打开右侧面板，在顶部选配置和模型。
3. 输入问题。可以粘贴截图、拖入视频或文本文件。
4. 视频会抽取 8 帧当图片发送；不处理音轨。
5. 回复流式显示。历史可搜索、重命名、删除、导出 Markdown。

## 权限

- `net:api.deepseek.com`：只连 DeepSeek。
- `secrets`：API Key 存系统钥匙串，插件读不到明文。
- `storage`：本地对话历史。
- `clipboard`（可选）：复制代码块。

## 说明

- 不是 agent，不改代码、不跑命令。
- 插件免费；模型费用由 DeepSeek 按你的 Key 收取。
- 不是 DeepSeek 官方产品。

反馈：https://github.com/13989182073/openidea-deepseek-chat/issues · luck-one@qq.com
