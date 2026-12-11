# AGENTS.md

DeepSeek 随手问（OpenIDEA 插件）的开发规范。改代码、发布、排查问题都按本文执行。

---

## 零、强制规则：改完必须自动提交并推送（MUST）

任何一次改动（代码、设置、图标、文案、文档）在自测通过后，必须：

1. 行为有变化时更新 `plugin/plugin.toml` 的 `version` 与 `change-notes`
   （`rust/Cargo.toml` / `Cargo.lock` 同步）。
2. 运行 **`bash ship.sh "<提交信息>"`**：构建、测试、提交，并推送 GitHub 的
   `main` 与 `master`。**本项目只用 GitHub，不接 Gitee。**
3. 确认 `git status` 干净，两个分支指向同一个提交。
4. 回复里给出 commit hash、版本、测试结果和推送结果。

禁止：只改不提交、只提交不推送、`push -f`、提交 `.secrets/` / `rust/target/` /
`toolchain/`、推送失败还假装成功。推送失败必须如实报告。

---

## 一、项目是什么

OpenIDEA 的**多模态 DeepSeek 对话面板**：右侧聊天视图，支持文字、图片、视频抽帧、文本附件；流式回复；本地历史；多套 API Key。

**不是 agent**：不改代码、不跑命令、不索引项目。目标是「在 IDE 里随手问一句」，不是第二个 coding assistant。

- 核心：Rust，编译为 `wasm32-wasip2`。
- 插件 id：`luckone.deepseek-chat`；发布者：`luckone`。
- 仓库（只推 GitHub）：`https://github.com/13989182073/openidea-deepseek-chat`。
- 不是 DeepSeek 官方产品；插件免费，模型费用由用户 API Key 承担。

### 目录

| 路径 | 作用 |
|---|---|
| `plugin/plugin.toml` | 清单：右侧视图、命令、状态栏、设置、secrets、能力 |
| `plugin/settings/general.json` | 模型、Key 配置、上下文条数、历史条数 |
| `plugin/locales/zh-CN.json` | 清单/设置/secrets 的中文翻译 |
| `plugin/web/index.html` | 聊天面板：流式渲染、图片粘贴、视频抽帧、历史 |
| `plugin/dist/plugin.wasm` | 构建产物 |
| `rust/src/lib.rs` | 视图消息、DeepSeek 请求、流式、存储、profile |
| `rust/src/protocol.rs` | 纯逻辑：请求体、SSE 解析、标题、导出（可单测） |
| `vendor/openidea-plugin/` | OpenIDEA Rust SDK（Apache-2.0，不随手改） |
| `docs/DESIGN.md` | 架构与消息协议 |
| `docs/PROMOTION.md` | 上架与推广清单 |

---

## 二、构建 / 测试 / 安装

```bash
bash build.sh
```

依次：`cargo test` → 编译 `wasm32-wasip2` → 复制到 `plugin/dist/plugin.wasm`。
本机没有独立工具链时会复用 `../openidea-stocker/toolchain/rust`；CI 用系统 Rust。

测试要求：

- 改 `protocol.rs`（请求体、SSE、标题、错误）→ 必须补/跑 `cargo test`。
- 改 `lib.rs` 的流式/存储/Key 选择 → 至少跑 `cargo test`，并在 IDE 里手动验证。
- 改 `web/index.html` → 先抽脚本跑 `node --check`，再在 IDE 里打开面板确认。
- 真机至少验证：Key 测试、首字流式、停止、历史、图片、视频抽帧、语言切换、多窗口。
- 改设置页 → 在 IDE 里打开 `设置 › 插件 › DeepSeek` 确认字段和 Secrets。
- 发布前 → `bash scripts/audit-secrets.sh` 必须 PASS。

---

## 三、硬性约束

1. **核心必须是 Rust `wasm32-wasip2`**；不要用 Python / componentize-py。
2. **网络只允许 `net:api.deepseek.com`**。不要加其他 host、遥测、广告、统计；不要抓网页版 cookie。
3. **UI 是右侧 WebView + 状态栏 + 命令面板**，不是左侧边栏。不要加 agent、工具调用、文件编辑、项目索引。
4. **Key 只走 secrets**：`[[contributes.secrets]]` 声明，请求头用 `{{secret:<name>}}`；插件只做 `secret_is_set`，绝不调用 `secret_set`/`secret_get`，绝不读取、打印、落库或下发 WebView 明文。发布前必须跑 `bash scripts/audit-secrets.sh`。
5. **流式用 `fetch_stream` + 页面轮询**：视图消息按命令预算（5s），每次 `poll` 只读一小段（最多 80 个事件），页面约 70ms 再拉一次；不要一次阻塞读完。
6. **DeepSeek 官方 API 没有原生视频**：视频在 WebView 里抽 8 帧作为图片发；不处理音轨，文案必须写清楚「抽帧」。
7. **历史**：storage key `deepseek.chat.v1.*`；最多 64 MiB。旧图片只存缩略图；写入失败先丢缩略图，再丢最旧对话。
8. **中英文**：manifest/设置/locales 用英文源串 + `zh-CN.json`；面板 UI 用 `host::locale()` 判断中英文。
9. **隐私**：只连 `api.deepseek.com`；Markdown 先转义 HTML，链接只放行 http(s)；不记录 prompt/Key。
10. **许可证**：Apache-2.0；保留 `plugin/LICENSE`、`plugin/NOTICE`；写明不是 DeepSeek 官方产品。

---

## 四、聊天模型

### 消息协议

页面 → 组件：`hello`、`send`、`poll`、`stop`、`new`/`open`/`delete`/`rename`/`export`/`clear`、`pref`、`test`、`settings`、`secrets`、`open-web`、`copy`。

组件 → 页面：`state`、`conversations`、`started`、`delta`、`thinking`、`busy`、`done`、`error`、`need-key`、`toast`、`test`、`export`。

### 发送

1. 页面发 `send`，组件校验文字/图片/视频帧/文本文件与大小。
2. 检查当前 profile 的 `secret_is_set`；没有就回 `need-key`。
3. 构建 OpenAI 兼容 `/chat/completions` 请求（`stream: true`）。
4. `fetch_stream` 等响应头；非 200 读错误体，回 `error` + `idle`。
5. 200 后把用户消息落库，回 `started`，开始 SSE。
6. `poll` 每次读一小段，回 `delta`/`thinking`；`[DONE]` 或错误 → 落库助手消息，回 `done`。
7. `stop` 丢弃流，保留已收到的部分，回 `done`（`stopped: true`）。

### 历史

| key | 内容 |
|---|---|
| `deepseek.chat.v1.index` | `[{id,title,updated}]` |
| `deepseek.chat.v1.chat.<id>` | `{id,title,updated,messages[]}` |
| `deepseek.chat.v1.current` | 当前对话 id |
| `deepseek.chat.v1.prefs` | `{profile,model}` |

`StoredMessage = {role,text,images:[{name,thumb}],created}`。当前轮全图只进请求，不落库。

### 视频

WebView 的 `<video>` + canvas：均匀抽 8 帧，最长边 960px、JPEG 0.8；每帧带 `[frame at mm:ss]`；首帧 320px 缩略图存历史。编码不支持时给明确提示。

---

## 五、常见改动

### 加一种附件

1. `web/index.html`：`addFiles` 分类、附件 chip、`currentPayload`；
2. `protocol.rs`：请求体里加内容块或文本；
3. `lib.rs`：`start_send` 校验大小/数量，历史只存必要元数据；
4. 加单测 + 真机验证。

### 改模型

1. `lib.rs` 的 `MODELS`；
2. `plugin/settings/general.json` 的 `enum`；
3. `web/index.html` 的 `modelLabel`；
4. `locales/zh-CN.json`；
5. 文案/README 同步。

### 改面板 UI

只改 `plugin/web/index.html`；保持无外部依赖（无 CDN、无远程字体）。改完抽脚本 `node --check`，再在 IDE 里手动看流式、滚动、粘贴、拖拽。

### 改历史/上下文限制

`max_context()` / `history_limit()` 的 clamp、设置页 `minimum`/`maximum`、README 三处同步。

### 加命令

`plugin/plugin.toml` 的 `[[contributes.commands]]` + `lib.rs::run_command` + `locales` 翻译；按钮只能引用已声明命令。

## 六、发布与上架（AI 全程操作）

**发版与上架由 AI 完成，用户只需在发版前于对话里确认一次**，不需要手动点网页、
打 tag、下载包或改登记仓库。GitHub API 的 token 从本机 git 凭据管理器读取，
只在 shell 变量里使用；禁止 `echo`、写文件、提交或发到聊天。

签名私钥在本地 `.secrets/luckone.key`（已 gitignore），对应 GitHub secret
`PUBLISHER_KEY`；`.oiplugin` 由 GitHub Actions 自动签名。

### 6.1 发版

1. 改 `plugin/plugin.toml` 的 `version` + `change-notes`（`rust/Cargo.toml` /
   `Cargo.lock`、README 版本同步）。
2. `bash scripts/audit-secrets.sh` 必须 PASS。
3. `bash ship.sh "<提交信息>"`；确认 `git status` 干净、`main` 与 `master`
   指向同一提交。
4. 打 tag 并推送（tag 必须等于 `plugin/plugin.toml` 的 version）：

   ```bash
   VERSION=$(sed -n 's/^version = "\(.*\)"/\1/p' plugin/plugin.toml | head -1)
   git tag "v$VERSION"
   git push origin "v$VERSION"
   ```

5. GitHub Actions `release.yml` 会跑测试、编译 `wasm32-wasip2`、用
   `PUBLISHER_KEY` 签名打包，并创建 Release（`.oiplugin` + `SHA256SUMS.txt`）。

### 6.2 等待并校验签名包

网络偶尔重置，间隔 15 秒重试，直到两个资产都出现：

```bash
BASE="https://github.com/13989182073/openidea-deepseek-chat/releases/download/v$VERSION"
curl -fsSL -o "/tmp/luckone.deepseek-chat-$VERSION.oiplugin" "$BASE/luckone.deepseek-chat-$VERSION.oiplugin"
curl -fsSL -o /tmp/SHA256SUMS.txt "$BASE/SHA256SUMS.txt"
sha256sum "/tmp/luckone.deepseek-chat-$VERSION.oiplugin"   # 必须与 SHA256SUMS 一致
unzip -p "/tmp/luckone.deepseek-chat-$VERSION.oiplugin" plugin.toml | head -10
```

最后一条用来核对包内 `version` 与 `change-notes`。

### 6.3 更新登记仓库并创建 / 更新 PR

登记仓库是 `l0ng-ai/openidea-plugins`；只需 `plugins/luckone.deepseek-chat.toml`
（publisher `luckone` 已注册，不改 `publishers/luckone.toml`）。

本地 clone 固定放在 `D:\code\openidea-plugins-registry`（不存在才 clone）：

```bash
git clone https://github.com/13989182073/openidea-plugins.git D:/code/openidea-plugins-registry
cd D:/code/openidea-plugins-registry
git remote add upstream https://github.com/l0ng-ai/openidea-plugins.git  # 已有则跳过
```

- **已有未合并的 PR**：切到它的分支，更新文件，push 同一分支。
- **没有 PR**：`git fetch upstream`，从 `upstream/main` 建分支
  `luckone-deepseek-chat-$VERSION`，文件不存在就新建。
- **保留所有已登记的旧版本**，最新版本放最后：

  ```toml
  repository = "https://github.com/13989182073/openidea-deepseek-chat"

  [[versions]]
  version = "X.Y.Z"
  package = "https://github.com/13989182073/openidea-deepseek-chat/releases/download/vX.Y.Z/luckone.deepseek-chat-X.Y.Z.oiplugin"
  sha256 = "<SHA256SUMS.txt 中的值>"
  ```

- 提交并推到 fork：`git push origin "luckone-deepseek-chat-$VERSION"`。

创建 / 更新 PR（token 只在 shell 变量里，禁止打印或落盘）：

```bash
token=$(printf 'protocol=https\nhost=github.com\n\n' | git credential fill | sed -n 's/^password=//p')
# 新建 PR：
curl -s -X POST -H "Authorization: Bearer $token" \
  -H "Accept: application/vnd.github+json" \
  https://api.github.com/repos/l0ng-ai/openidea-plugins/pulls \
  -d '{"title":"Add luckone.deepseek-chat '"$VERSION"'","head":"13989182073:luckone-deepseek-chat-'"$VERSION"'","base":"main","body":"..."}'
# 已有 PR：PATCH /pulls/<number> 改 title/body
# 回复评审：POST /issues/<number>/comments
```

### 6.4 评审、CI 与合并

1. 评审指出问题时：改代码 → 升版本 → `ship.sh` → 新 tag → 重复 6.2–6.3，
   在 PR 评论里说明修复内容。外部贡献者 token 调 `requested_reviewers` 会 404，
   在评论里请维护者复审即可。
2. 必须等 Registry CI 在**当前 PR HEAD** 上通过（维护者以此为准）。
3. 维护者合并后，确认 `main` 上已是新版本：

   ```bash
   curl -s https://raw.githubusercontent.com/l0ng-ai/openidea-plugins/main/plugins/luckone.deepseek-chat.toml
   ```

4. 索引重建约 1 小时；可轮询
   `https://github.com/l0ng-ai/openidea-plugins/releases/download/index/index.json`
   确认出现 `luckone.deepseek-chat`。用户如仍看不到，在 IDE
   `设置 › 插件` 齿轮菜单点 **重新扫描插件**（唯一可能需要用户点一下的地方）。

**密钥红线**：`.secrets/`、`publisher.key`、GitHub token 一律不得写入仓库、
日志或聊天。泄露时不要用旧密钥背书新密钥，直接申请吊销。

---

## 七、给 AI 的工作方式

1. 先读本文和 `docs/DESIGN.md`，再改代码。
2. 最小改动，不要顺手重构。
3. 改完必须 `bash ship.sh`；测试/推送失败如实报告。
4. 不确定的地方先问，不要擅自扩大范围（尤其不要加 agent、额外网络 host、账号体系）。
5. **发版与上架按 §六 全程由 AI 完成**：打 tag、等签名包、校验 SHA-256、
   更新登记仓库、创建/更新 PR、盯 Registry CI 到合并。不要让用户手动操作 GitHub；
   只有平台权限限制（如 `requested_reviewers` 返回 404）才让用户点网页。

---

## 八、新插件通用规范（MUST，复制到每个新插件）

**以后新建 OpenIDEA 插件都按本节执行，不要每次重新交代。** 新建时以本仓库为模板
（或复制本文件、`build.sh`、`ship.sh`、`toolchain/setup.sh`、`vendor/`、`.github/`、
`plugin/` 骨架），然后替换 id、名称、命令、设置和文案。

### 8.1 仓库与许可

- **只用 GitHub**，不用 Gitee；仓库名 `openidea-<plugin>`，public。
- Apache-2.0；包内保留 `plugin/LICENSE`、`plugin/NOTICE`。
- `.gitignore` 必须包含：`.secrets/`、`rust/target/`、`toolchain/rust|dl|unpacked|cargo-home/`、
  日志和临时文件。
- `AGENTS.md` + `CLAUDE.md` 随仓库提供；`ship.sh` 只推 GitHub 的 `main` 和 `master`。

### 8.2 清单与版本

- 插件 id：`luckone.<name>`，发布者 `luckone`；`engines.openidea = "^1.22"`。
- **版本从 1.0.0 开始**；每次行为变化按语义化版本递增，并更新 `change-notes`。
- `description` 一行、可搜索；`description-file = "description.md"`。
- 图标：20×20 单色 `#6C707E`，描边/填充写在**子元素**上（宿主会丢弃根元素属性），
  实心比细线更醒目。
- 能力最小化；在 `[capabilities.reasons]` 逐项说明用途；不需要网络就不要申请网络。

### 8.3 中英文（MUST，面向全球用户）

- `plugin/description.md`（中文默认）+ `plugin/description.en.md`（英文）；
  索引会带 `descriptionLocales`，英文关键词也能搜到。
- **插件详情页显示的是主文件 `description.md`**，所以 `description.md` 里也必须
  带一段完整英文概览（入口、功能、默认值、反馈），不能只在 `.en.md` 里写。
- `plugin/locales/zh-CN.json`：把**英文源字符串**（命令标题、设置分组/字段、
  能力理由、状态栏 tooltip）翻译成中文；运行时用 `host::locale()` 判断中英文。
- README 至少提供中文完整说明；英文概览/搜索词不能缺。
- **搜索关键词（MUST）**：`description.md` 和 `description.en.md` 末尾各写一行
  「搜索关键词 / Search keywords」，覆盖：功能同义词、身体部位、使用场景、
  常见英文缩写、中文口语说法。manifest 的 `description` 一行也要自然带上核心词。
  市场只索引名称、描述、分类，不写关键词很难被搜到。

### 8.4 入口与使用说明（MUST）

- **必须写清楚插件出现在哪里**：侧栏/工具窗口/状态栏/命令面板/通知。
  如果**没有侧栏**，要明确写“不会出现在侧边栏，入口在右下角状态栏”。
- 写清楚：怎么暂停/恢复、设置页路径、通知按钮各自做什么、首次使用步骤。
- 通知按钮只放可逆的低代价操作；「今天不再提醒」这类重操作放状态栏菜单，
  不和高频按钮挤在一起。
- 概览 `description.md/en.md` 里必须有这段入口说明；不能只靠 README。
- **必须带截图**：`docs/images/` 放 1–3 张 PNG（主界面/状态栏、通知、设置页），
  README 用相对路径嵌入；如果不是真机截图（是示意/模拟），图注写“界面示意”。
- 新插件如果入口隐蔽（状态栏、通知），截图和文字说明是硬性要求，不是可选。

### 8.5 联系方式（MUST）

每个插件的 README、`plugin/README.md`、`plugin/description.md` 和
`plugin/description.en.md` 都要有：

- GitHub Issues：`https://github.com/13989182073/<repo>/issues`
- 邮箱：`luck-one@qq.com`

### 8.6 发版规则（MUST）

1. 改完 → 更新版本/`change-notes` → `bash ship.sh "<提交信息>"`（构建、测试、
   提交、推 GitHub `main` + `master`）。
2. **发版与上架全程由 AI 操作**（完整步骤见 §六）：用户只需在发版前于对话里
   确认一次。AI 负责打 tag `vX.Y.Z`、等 GitHub Actions 签名包、核对
   SHA-256/包内版本、更新 `plugins/luckone.<name>.toml`（保留旧版本）、创建或
   更新 PR、盯 Registry CI 到合并。不要要求用户手动点网页。
3. 旧版本条目要保留，方便旧 IDE 选择能加载的版本。
4. **私钥**：本地 `.secrets/luckone.key`，GitHub Actions secret `PUBLISHER_KEY`；
   绝不提交、绝不在聊天/截图里贴出。泄露时不要用旧密钥背书新密钥，直接申请吊销。

### 8.7 测试与质量

- Rust 单元测试覆盖调度、设置解析、重启策略、文案分支；改逻辑必须跑 `cargo test`。
- 真机验证通知、状态栏、设置页、定时器；汇报时如实说明跑了什么、结果如何。
- 核心必须是 Rust `wasm32-wasip2`；不要用 Python / componentize-py（32 instance 上限）。
- **多窗口（MUST）**：一个插件只保留**一个全局计时/状态**，不要按窗口重复计时；
  到点通知用最近聚焦窗口的 `Project::notify`，订阅 `editor-focused` / `file-opened` /
  `project-closed` 跟踪窗口，无项目上下文再回退全局通知。启用多窗口路由时先手动
  切换窗口验证一次，确认提醒只出现在当前项目。

### 8.8 推广（MUST）

每个插件都要有 `docs/PROMOTION.md`，至少包含：

- 一句话定位 + 目标用户 + 差异点；
- 中英文搜索关键词（名称/概览里原样出现；概览末尾必须有「搜索关键词」一行，
  覆盖功能、身体部位、场景、同义词、英文缩写）；
- 截图/GIF 计划（15–25 秒演示：入口 → 通知 → 设置 → 恢复）；
- 发布渠道：OpenIDEA 社区登记仓库、OpenIDEA Discussions、V2EX/掘金/少数派/知乎/
  小红书/B 站等；英文 X/Reddit/HN；
- 隐私/免责声明（如健康类插件必须写“不是医疗建议”）；
- 下载量/issue 反馈的跟踪方式。

### 8.9 新插件自查清单

- [ ] GitHub public、Apache-2.0、LICENSE/NOTICE
- [ ] id `luckone.<name>`、版本 1.0.0、engine ^1.22
- [ ] 中英文概览（主文件含英文段）+ locales + 运行时双语
- [ ] 概览末尾有中英文「搜索关键词」，manifest 描述带核心词
- [ ] 入口说明（含“没有侧栏”这类事实）+ 截图
- [ ] 联系方式（Issues + 邮箱）四处都有
- [ ] 单元测试通过、真机验证（含多窗口切换后提醒窗口正确）
- [ ] `docs/PROMOTION.md`
- [ ] `bash ship.sh` 推送 GitHub main/master
- [ ] 发版前征得用户确认；发版后登记仓库 PR
