# Avalon 车机助手（丰田 8155 / 德赛 23MM）资料归档

> 归档日期：2026-12-15  
> 归档原因：作者通知相关服务即将关闭；同时 `easy_hijack_avalon_8155` 仓库在归档时已不可公开访问，故把能拿到的源码、说明、脚本和线上分发物集中保存一份到本仓库，便于后续查阅与离线复用。  
> 原作者：`metty777`（MIT License；内置的沙发管家为第三方软件，不适用 MIT，见各目录内原始 LICENSE / README）。

## 目录结构

```text
third_party/avalon-headunit/
├── README.md                          # 本文件：归档说明、来源、校验值
├── upstream/
│   └── desay-23mm-headunit/           # 作者前一个仓库，完整克隆（公开可访问）
├── salvaged/
│   └── easy_hijack_avalon_8155/       # 「Avalon 精简版助手」仓库，仅抢救到部分文件
│       ├── README.md                  # 原仓库 README（12-14 抓取）
│       ├── docs/PLAN.md               # 原仓库 docs/PLAN.md（精简版方案）
│       ├── lite-apk/build.py          # 原仓库 lite-apk/build.py（APK 构建脚本）
│       └── recovered-from-apk-vc117/  # 由线上 vc117 APK 反编译/分析得到的参考材料
└── artifacts/
    └── 2026-12-15/                    # 线上 COS 分发物快照（原样保存）
        ├── install.sh
        ├── AvalonLite-2.7-code117.apk
        ├── shafa-car-4.9.53.apk
        ├── version.json
        ├── catalog.json
        ├── 亚洲龙车机助手安装步骤.pdf
        └── SHA256SUMS.txt
```

## 一、上游仓库状态

### 1. `metty777/desay-23mm-headunit`（已完整克隆）

- 地址：<https://github.com/metty777/desay-23mm-headunit>
- 归档时仍为 public，克隆 HEAD：`0290eab4b5ef13c0fa7ea5f4c197a3612e993aa3`
- 最近提交时间：2026-12-09 19:18:00 +0800（`README：两处能力口径校准——升级顺序标明"通用建议"，车辆信号由"没做到"改为"控制侧空白"`）
- 内容：研究记录 `README.md`、`source/`（gateway / bridge / emu 等研究源码与脚本）、`apk/AvalonHelper30.apk`、`apk/AvalonPuller18.apk`、`apk/安装说明.txt`、`docs/` 截图与资源、`LICENSE`
- 说明：归档时移除了其 `.git/` 与 `.gitignore`，避免嵌套仓库和忽略规则干扰本仓库；文件内容未改动。

### 2. `metty777/easy_hijack_avalon_8155`（归档时已不可访问，仅部分抢救）

- 地址：<https://github.com/metty777/easy_hijack_avalon_8155>
- 归档当天再次访问时：GitHub API 返回 `Not Found`，`git clone` / `codeload` 均为 404，用户公开仓库列表中也只剩 `desay-23mm-headunit`。推测作者已删除或设为私有，无法再完整克隆。
- 已抢救保留（此前抓取/下载的本地副本）：
  - `salvaged/easy_hijack_avalon_8155/README.md`（完整 README，2026-12-15 09:22 抓取）
  - `salvaged/easy_hijack_avalon_8155/docs/PLAN.md`（精简版方案，2026-12-15 09:23 抓取）
  - `salvaged/easy_hijack_avalon_8155/lite-apk/build.py`（APK 构建脚本）
- **未抢救到的内容**：原始 `lite-apk/src/**/*.java`、`lite-apk/res/**`、`desktop/**`、`tools/install.sh.tmpl`、`docs/验收_M1.md`、截图等（仓库消失前未完整克隆）。
- 线上实际分发的 `vc117` APK 已保存在 `artifacts/2026-12-15/`；其反编译参考代码见 `recovered-from-apk-vc117/`（**注意：这是反编译分析结果，不是作者原始源码，变量名/控制流不可与源码等同**）。

## 二、线上分发物快照（`artifacts/2026-12-15/`）

作者通知分发服务器（腾讯云 COS `8155apk-1258228274.cos.ap-beijing.myqcloud.com`）即将关闭，现将 2026-12-15 实测下载到的文件原样保存。原始下载地址、响应头与更名对照见 `artifacts/2026-12-15/download-info.txt`。

| 文件 | 保存名 | 大小（字节） | SHA-256 |
|---|---|---:|---|
| 安装脚本 | `install.sh` | 15,783 | `b5780dbdef48152b9e2b271fae1baf9178f274ba455f215076b02e97a10aa87f` |
| Avalon 精简版 v2.7-lite (vc117) | `AvalonLite-2.7-code117.apk` | 10,655,001 | `3adc13b63b0a27f2f50b5c99ddea09a4acee92959d681e094425612b969af880` |
| 沙发管家 HD 4.9.53 (vc339) | `shafa-car-4.9.53.apk` | 11,560,273 | `c682d8a23021af7720199b28e5dcff9066543dc19f51498464a71276cd99d74e` |
| 更新清单 | `version.json` | 460 | `3c22a937f8da41c7eaf03f831eb732079e765912ec6888b0f9f88ad32b561f8d` |
| 应用商店清单 | `catalog.json` | 2,257 | `978242a6b5ce598bc1b95fbb2c722ed07e85ed78ae7d21823581a305b68a6b85` |
| 安装步骤 PDF（本仓库整理） | `亚洲龙车机助手安装步骤.pdf` | 373,041 | `28bed58a0d3006e87eb0df5a09d22ac560e4fca86ec4ee3102501c853be62174` |

说明：

- 2026-12-15 实测时这些 URL 均为 `HTTP 200`；APK 的实际大小、SHA-256 与 `version.json` / `catalog.json` 中登记的完全一致。线上 `version.json` 记录的助手版本是 `117`（`2.7-lite`），而 GitHub 公开仓库/Release 当时只到 `vc110`。
- `install.sh` 内写死了 COS 下载地址。服务器关闭后直接重跑该脚本会失败；如需离线重装，可把 APK 放到自建局域网 HTTP 服务，并改写脚本中的 `COS` / `COS_HTTP`（以及校验常量保持原值），或使用已有的助手内「应用商店」无法再联网拉清单时手动安装归档 APK。请只在车机上使用这些文件，不要在电脑上直接执行 `install.sh`。
- `version.json`、`catalog.json` 是 2026-12-15 当日快照，记录当时线上版本与商店条目。
- 安装包是作者原样签名的二进制（助手证书 CN=Avalon Gateway；沙发管家为第三方官方签名），归档未做任何修改；本仓库不包含作者签名私钥（`probe.jks`）。

## 三、`recovered-from-apk-vc117/`（反编译分析材料）

由 2026-12-15 下载到的 `AvalonLite-2.7-code117.apk` 用 androguard 4.1.4 静态分析得到：

| 文件 | 内容 |
|---|---|
| `avalon_decompiled.java` | DAD 反编译的顶层类源码（MainActivity、OverlayService、AutoService、AutoDrive、FwScripts、GuardianService、WhitelistClient、WhitelistScreen、AppsNetScreen、GbookNetWhitelist、StoreScreen、Updater、ApkProvider、SelfEnable 等） |
| `inner.java` | 部分内部类反编译结果（MainActivity$ / OverlayService$ / AutoService$） |
| `avalon_report.txt` | APK Manifest、权限、组件、证书、全部类/方法/字节码指令及筛选字符串的完整报告 |
| `fw.sh` | 从 APK `assets/scripts/fw.sh` 提取的防火墙脚本（vc117 中已无调用入口，仅代码残留） |
| `auto_service_config.xml` | 无障碍服务配置文件（解码为明文 XML） |
| `tools/` | 本次分析使用的 Python 脚本（`analyze_apk.py`、`decompile_apk.py`、`shafa_meta.py`、`xref.py`，需 androguard） |

## 四、许可与安全提示

- 作者项目代码为 MIT License（见 `upstream/desay-23mm-headunit/LICENSE` 及原仓库 README）；`shafa-car-4.9.53.apk` 为第三方软件「沙发管家」，版权归其原作者，不在 MIT 覆盖范围。
- APK 权限较高：`WRITE_SECURE_SETTINGS`、无障碍服务、悬浮窗、`REQUEST_INSTALL_PACKAGES` 等；包名固定 `com.autoai.appstore`、`targetSdk=22`、自签名。仅用于适配的 SWX157 固件亚洲龙车机，其他环境请自行评估风险。
- 所有二进制请以 `SHA256SUMS.txt` 核对后再使用。
