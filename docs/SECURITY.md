# API Key 与审计

## 结论

**这个插件不读取、不保存、不记录 DeepSeek API Key。**

Key 只存在于 IDE 的 Secrets（系统钥匙串）里；插件只判断“有没有设置”，
请求时使用 `{{secret:<name>}}` 占位符，由宿主在发出请求前替换。插件代码拿不到明文。

## 数据流

1. 用户在 `设置 › 插件 › DeepSeek › Secrets` 输入 Key。
2. IDE 把 Key 存进系统钥匙串（宿主实现；见下方“宿主存储”）。
3. 插件只调用 `host::secret_is_set("api-key-personal")`，拿到 `true/false`。
4. 插件构造请求头：

   ```text
   Authorization: Bearer {{secret:api-key-personal}}
   ```

5. 宿主在真正发出 HTTPS 请求时替换占位符；插件没有读取 Key 的接口。
6. 插件 `storage` 只写：对话索引、对话正文、缩略图、profile/model 偏好。

## 明确禁止

- 不调用 `host::secret_set` / `host::secret_get`（插件接口本身也没有 get）。
- 不把 Key 写进 `storage`、文件、设置页或 WebView。
- 不把 Key 放进日志、错误消息、通知、导出内容。
- WebView 没有 Key 输入框；页面只收到 `secret: { personal: true/false }`。
- 发布包里没有 `.secrets/`、`.key`、`publisher.key`。

## 错误脱敏

服务器或传输错误理论上可能回显请求头。插件在把错误显示到页面或写日志前，
会把 `sk-...` 和 `Bearer ...` 统一替换成 `sk-***` / `Bearer ***`。
对话历史不保存错误原文。

## 自动审计

发布前运行：

```bash
bash scripts/audit-secrets.sh
```

它检查：

- `rust/src` 里没有 `secret_set` / `secret_get`；
- 每个 `Authorization` 都跟着 `{{secret:...}}`；
- `storage::set` 的参数不含 secret/authorization；
- 源码里没有 16 位以上的 `sk-...` 真 Key；
- WebView 没有 password/Key 输入，设置页没有 Key 字段；
- `git ls-files` 没有被跟踪的 `.secrets`、`*.key`、credential；
- `dist/*.oiplugin` 里没有 `.secrets`、`*.key`、credential。

## 宿主存储说明

OpenIDEA 的 Secrets 实现优先把值交给系统钥匙串；其源码
（`crates/ide-host/src/plugins/api/secrets.rs`）在钥匙串不可用时有一个文件回退存储。
这是 IDE 侧的行为，不是插件写入的。

如果审计要求“连宿主也不能持久化 Key”，需要和 IDE 侧确认，或改成
**每次会话手动输入、只放内存** 的模式。后者的代价：

- Key 会经过 WebView 和插件内存（审计面反而更大）；
- 插件代码要自己拼 `Authorization`，无法使用宿主占位符；
- 每次重启/空闲回收后要重新输入。

不建议默认这样做；当前方案已经是“插件零接触 Key”的最优解。

## 发布签名 Key

`.secrets/luckone.key` 是**插件发布签名私钥**，不是 DeepSeek API Key：

- 已被 `.gitignore` 忽略，不进入仓库；
- 不进入 `.oiplugin` 包；
- 只通过 GitHub Actions secret `PUBLISHER_KEY` 使用；
- 泄露时申请吊销，不复用。
