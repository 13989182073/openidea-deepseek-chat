#!/system/bin/sh
# ============================================================================
# Avalon 精简版 · 一键静默安装（由 easy_hijack 桌面端生成，勿手改）
#   生成时注入 5 个常量：服务器地址 / 包文件名 / 字节数 / sha256 / versionCode
#   用法（车机工程模式 → 以太网检测控制台，两条独立命令）：
#     1) curl -m 900 -o /sdcard/install.sh http://<PC-IP>:8090/install.sh
#     2) sh /sdcard/install.sh
#   想换服务器地址（不改文件）：sh /sdcard/install.sh http://<PC-IP>:8090
#   只想补装沙发管家：      sh /sdcard/install.sh --shafa    （助手本体不动）
#   ⚠️ 落地路径用 /sdcard/install.sh 而不是 /sdcard/c2/install.sh：
#      白纸车的 /sdcard/c2 可能还不存在，curl 会报 (23) Failed writing body。
#   本脚本不依赖 root：控制台本身以 uid1000 运行，pm install / pm grant 都够用。
#   全流程写 /sdcard/c2/install.log（纯 ASCII），末尾 cat 一次给结论。
#
#   本脚本负责的三处授予，每处都带「回读」，不拿命令返回码当成功：
#     ① WRITE_SECURE_SETTINGS —— pm grant（signature 级，只有 pm grant 能给）
#     ② 沙发管家装权         —— appops set REQUEST_INSTALL_PACKAGES allow
#     ③ 其余普通权限         —— targetSdk 22 安装即授，无需任何动作
#   不负责的：无障碍服务（不是权限，是 secure 设置；本 ROM uid1000 下 settings put 会 NPE，
#   只能由持钥的助手自己写 —— install 完成打开助手时首启自写）。
# ============================================================================
COS="https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite"
COS_HTTP="http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite"
BASE="$COS"
APK="avalon/AvalonLite-2.7-code117.apk.1"
APK_HTTP="${COS_HTTP}/${APK}"
SZ=10655001
SHA="3adc13b63b0a27f2f50b5c99ddea09a4acee92959d681e094425612b969af880"
VC=117
PKG="com.autoai.appstore"
ACT="$PKG/cn.metty.avalon.MainActivity"
L=/sdcard/c2/install.log
DST="/sdcard/c2/$(basename "$APK")"
FAIL=""

exec 2>&1
mkdir -p /sdcard/c2 2>/dev/null
: > "$L"
log() { echo "$@" >> "$L"; }

# 参数：http://… 换服务器地址；--shafa 只补装沙发管家（不改助手本体）
MODE="all"
for ARG in "$@"; do
    case "$ARG" in
        --shafa) MODE="shafa" ;;
        http*)   BASE="${ARG%/}" ;;
    esac
done
URL="$BASE/$APK"

log "=== lite install $(date) ==="
log "url=$URL"
log "expect size=$SZ sha=$SHA vc=$VC"

# ---- 0. 工具探测 -----------------------------------------------------------
HAS_CURL=0
if command -v curl >/dev/null 2>&1; then HAS_CURL=1; fi
HAS_SHA=0
if command -v sha256sum >/dev/null 2>&1; then HAS_SHA=1; fi
log "curl=$HAS_CURL sha256sum=$HAS_SHA mode=$MODE"
if [ "$HAS_CURL" = 0 ]; then
    log "TOOL_BAD: no curl on this build"
    cat "$L"
    exit 1
fi

# ---- 1..5 只有 MODE=all 才装助手本体（--shafa 时跳过）----------------------
if [ "$MODE" = "all" ]; then

# ---- 1. 下载（最多两次）----------------------------------------------------
TRY=0
while [ $TRY -lt 2 ]; do
    TRY=$((TRY + 1))
    rm -f "$DST"
    if [ $TRY -eq 1 ]; then U="$URL"; else U="$APK_HTTP"; fi
    curl -m 900 -s -f -o "$DST" "$U"
    GOT=$(stat -c %s "$DST" 2>/dev/null)
    log "attempt $TRY size=${GOT:-0}"
    if [ "$GOT" = "$SZ" ]; then break; fi
done

GOT=$(stat -c %s "$DST" 2>/dev/null)
if [ "$GOT" != "$SZ" ]; then
    log "SIZE_BAD: got ${GOT:-0} want $SZ"
    log "  HINT: 旧脚本或网络有问题；删掉旧文件重新下载本脚本再跑"
    log "  检查：电脑服务是否在跑？$URL 是否 200？车机与电脑是否同一局域网？"
    cat "$L"
    exit 1
fi
log "SIZE_OK"

# ---- 2. sha256 -------------------------------------------------------------
if [ "$HAS_SHA" = 1 ]; then
    SUM=$(sha256sum "$DST" 2>/dev/null | cut -d' ' -f1)
    log "sha=$SUM"
    if [ "$SUM" != "$SHA" ]; then
        log "SHA_BAD: 下载内容与预期不符（脚本里的地址可能还指向旧包）"
        log "  HINT: rm -f /sdcard/a.sh（凯美瑞是 c.sh），重新执行 curl 那条命令"
        rm -f "$DST"
        cat "$L"
        exit 1
    fi
    log "SHA_OK"
else
    log "SHA_SKIP: 本机无 sha256sum，只做尺寸校验（不推荐，但可继续）"
fi

# ---- 3. 流式静默安装（uid1000）--------------------------------------------
SID=$(pm install-create -r 2>/dev/null | grep '^Success:' | grep -oE '[0-9]+')
if [ -z "$SID" ]; then
    log "CREATE_FAIL: pm install-create 没返回 Success"
    cat "$L"
    exit 1
fi
log "SID=$SID"
# ⚠️ 本 ROM 的 SELinux 不允许 system_server 经 binder 接收 /sdcard(FUSE) 上的 fd ——
#    cmd 系命令（pm/appops/am）一旦把 stdout 重定向到 /sdcard 文件，就会报
#    "Failure calling service package: Failed transaction"。所以一律 `| cat` 走管道。
WRITE_RC=0
{ cat "$DST" | pm install-write -S "$SZ" "$SID" base - || WRITE_RC=$?; } 2>&1 | cat >> "$L"
if [ "$WRITE_RC" = 0 ]; then
    COMMIT_RC=0
    { pm install-commit "$SID" || COMMIT_RC=$?; } 2>&1 | cat >> "$L"
    log "commit_rc=$COMMIT_RC"
    if [ "$COMMIT_RC" != 0 ]; then
        log "INSTALL_FAIL: install-commit 非 0（签名不符/降级/空间不足？看下面版本回读）"
        FAIL="${FAIL}INSTALL "
    fi
else
    { pm install-abandon "$SID"; } 2>/dev/null | cat >/dev/null
    log "WRITE_FAIL rc=$WRITE_RC"
    cat "$L"
    exit 1
fi

# ---- 4. 版本回读（装没装上以这里为准）--------------------------------------
VCGET=$(dumpsys package "$PKG" 2>/dev/null | grep -oE 'versionCode=[0-9]+' | head -1 | grep -oE '[0-9]+')
log "installed versionCode=${VCGET:-none}"
if [ "$VCGET" = "$VC" ]; then
    log "VC_OK"
else
    log "VC_BAD: got ${VCGET:-none} want $VC（安装没生效，后面授权必然失败）"
    FAIL="${FAIL}VC "
fi

# ---- 5. 钥匙：WRITE_SECURE_SETTINGS（signature 级，只能 pm grant）---------
# 授予失败只有三种原因：① 包没装上；② manifest 没声明；③ 调用者没这个权限。
# 因此做「重试一次 + dumpsys 回读」，不以 pm grant 返回码为准。
GRANTED=0
if command -v pm >/dev/null 2>&1; then
    { pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS; } 2>/dev/null | cat >/dev/null
    log "grant_sent"
    sleep 1
    if ! dumpsys package "$PKG" 2>/dev/null | grep -q 'WRITE_SECURE_SETTINGS: granted=true'; then
        log "grant 第 1 次未见 granted=true，重试一次"
        { pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS; } 2>/dev/null | cat >/dev/null
        log "grant_retry_sent"
        sleep 1
    fi
    if dumpsys package "$PKG" 2>/dev/null | grep -q 'WRITE_SECURE_SETTINGS: granted=true'; then
        GRANTED=1
        log "WSS_OK: WRITE_SECURE_SETTINGS granted=true（回读确认）"
    else
        log "WSS_BAD: 回读仍不是 granted=true"
        log "  dumpsys 摘要：$(dumpsys package "$PKG" 2>/dev/null | grep 'WRITE_SECURE_SETTINGS' | head -3 | tr '\n' '|')"
        FAIL="${FAIL}WSS "
    fi
else
    log "WSS_BAD: 这个 shell 里没有 pm 命令"
    FAIL="${FAIL}WSS "
fi

# ---- 5.4 助手自己的「安装未知应用」（应用商店/自更新要装包）--------------
# 原来是只给沙发管家授了；助手现在自带商店和更新，也一并授上。
APPOP=$(appops get "$PKG" REQUEST_INSTALL_PACKAGES 2>/dev/null)
case "$APPOP" in
    *allow*) log "self_appop_already: $APPOP" ;;
    *)
        SELF_APPOP_BAD=1
        TRY3=0
        while [ "$TRY3" -lt 3 ]; do
            TRY3=$((TRY3 + 1))
            { appops set "$PKG" REQUEST_INSTALL_PACKAGES allow; } 2>/dev/null | cat >/dev/null
            log "self_appop_sent try=$TRY3"
            sleep 1
            APPOP=$(appops get "$PKG" REQUEST_INSTALL_PACKAGES 2>/dev/null)
            case "$APPOP" in
                *allow*) SELF_APPOP_BAD=0; break ;;
            esac
        done
        log "self_appop=$(printf '%s' "$APPOP" | tr '\n' ' ')"
        if [ "$SELF_APPOP_BAD" = 1 ]; then
            log "self_appop_BAD: 回读仍不是 allow"
            FAIL="${FAIL}SELF_APPOP "
        fi
        ;;
esac


# ---- 5.6 无障碍：直接写 secure 设置（uid1000 + WRITE_SECURE_SETTINGS）--------
# 悬浮球环形菜单的「返回」是 AutoService.back() -> performGlobalAction(GLOBAL_ACTION_BACK)，
# 必须让系统真的 bind 到 cn.metty.avalon.AutoService；只靠助手首启自写有时会晚一步。
A11Y_COMP="$PKG/cn.metty.avalon.AutoService"
A11Y_CUR=$(settings get secure enabled_accessibility_services 2>/dev/null)
case "$A11Y_CUR" in
    *"$A11Y_COMP"*) log "a11y_already: $A11Y_CUR" ;;
    *)
        case "$A11Y_CUR" in
            ""|"null") A11Y_NEW="$A11Y_COMP" ;;
            *) A11Y_NEW="$A11Y_CUR:$A11Y_COMP" ;;
        esac
        { settings put secure enabled_accessibility_services "$A11Y_NEW"; } 2>/dev/null | cat >/dev/null
        log "a11y_list_sent"
        ;;
esac
{ settings put secure accessibility_enabled 1; } 2>/dev/null | cat >/dev/null
log "a11y_flag_sent"
sleep 1
A11Y_CUR=$(settings get secure enabled_accessibility_services 2>/dev/null)
A11Y_EN=$(settings get secure accessibility_enabled 2>/dev/null)
log "a11y_services=${A11Y_CUR:-空} a11y_enabled=${A11Y_EN:-空}"
case "$A11Y_CUR" in
    *"$A11Y_COMP"*) log "A11Y_WRITE_OK" ;;
    *) log "A11Y_WRITE_BAD: settings put 没落地（此 ROM 可能 NPE），等助手首启自写" ;;
esac

fi  # MODE=all

# ---- 5.5 沙发管家（随包内置，助手装完立刻一起装 + 授装权）-------------------
# 沙发包就在助手的 assets/bundled-apks/ 里：桌面端释放到服务根，这里只下载+装+授权。
SHAFA="common/shafa-car-4.9.53.apk.1"
SHAFA_HTTP="${COS_HTTP}/${SHAFA}"
SHAFA_SZ=11560273
SHAFA_SHA="c682d8a23021af7720199b28e5dcff9066543dc19f51498464a71276cd99d74e"
SHAFA_VC=339
SHAFA_STATE="skip"
if [ -n "$SHAFA" ]; then
    log "-- shafa --"
    DST2="/sdcard/c2/$(basename "$SHAFA")"
    SVC=$(dumpsys package com.shafa.markethd 2>/dev/null | grep -oE 'versionCode=[0-9]+' | head -1 | grep -oE '[0-9]+')
    SHAFA_SAME=0
    if [ -n "$SVC" ]; then
        if [ "$SVC" = "$SHAFA_VC" ]; then SHAFA_SAME=1; fi
    fi
    if [ "$SHAFA_SAME" = 1 ]; then
        # 已经是同一版本：不重装（避免把用户手动升的版本降回来，也少一次杀进程风险）
        SHAFA_STATE="installed"
        log "SHAFA_ALREADY: 已是 vc=$SVC，跳过安装"
    else
        VERIFIED=1
        curl -m 900 -s -f -o "$DST2" "$BASE/$SHAFA" || curl -m 900 -s -f -o "$DST2" "$SHAFA_HTTP"
        GOT2=$(stat -c %s "$DST2" 2>/dev/null)
        if [ "$GOT2" != "$SHAFA_SZ" ]; then
            log "SHAFA_SIZE_BAD: got ${GOT2:-0} want $SHAFA_SZ"
            VERIFIED=0
        else
            if [ "$HAS_SHA" = 1 ]; then
                SUM2=$(sha256sum "$DST2" 2>/dev/null | cut -d' ' -f1)
                if [ "$SUM2" != "$SHAFA_SHA" ]; then
                    log "SHAFA_SHA_BAD: 校验不符，跳过安装"
                    VERIFIED=0
                fi
            fi
        fi
        if [ "$VERIFIED" != 1 ]; then
            if command -v unzip >/dev/null 2>&1; then
                log "SHAFA_FALLBACK: 从助手包里解出沙发包"
                unzip -o -j "$DST" 'assets/bundled-apks/*.apk' -d /sdcard/c2/ >> "$L" 2>&1
                GOT2=$(stat -c %s "$DST2" 2>/dev/null)
                if [ "$GOT2" = "$SHAFA_SZ" ]; then
                    VERIFIED=1
                    log "SHAFA_FALLBACK_OK"
                fi
            fi
        fi
        if [ "$VERIFIED" = 1 ]; then
            sleep 2   # 让 PMS 把上一个会话收尾干净，再开沙发会话
            SID2=$(pm install-create -r -d 2>/dev/null | grep '^Success:' | grep -oE '[0-9]+')
            if [ -n "$SID2" ]; then
                WRC=0
                { cat "$DST2" | pm install-write -S "$SHAFA_SZ" "$SID2" base - || WRC=$?; } 2>&1 | cat >> "$L"
                if [ "$WRC" = 0 ]; then
                    CRC=0
                    { pm install-commit "$SID2" || CRC=$?; } 2>&1 | cat >> "$L"
                    log "SHAFA_INSTALL_RC=$CRC"
                else
                    { pm install-abandon "$SID2"; } 2>/dev/null | cat >/dev/null
                    log "SHAFA_WRITE_FAIL rc=$WRC"
                fi
            else
                log "SHAFA_CREATE_FAIL"
            fi
            SVN=$(dumpsys package com.shafa.markethd 2>/dev/null | grep -oE 'versionName=[^ ]+' | head -1)
            if [ -n "$SVN" ]; then
                SHAFA_STATE="installed"
                log "SHAFA_INSTALLED: $SVN"
            else
                SHAFA_STATE="absent"
                log "SHAFA_ABSENT: 装完回读不到沙发管家"
            fi
        else
            SHAFA_STATE="unverified"
            log "SHAFA_SKIP_INSTALL: 文件没通过校验，未安装"
        fi
    fi
    # 装权：装没装上都尝试一次（appops 非幂等，先 get 后 set）
    # 先等 PMS 把新包注册完再授权（appops 按包名→uid，刚 install-commit 完立刻设会打空）
    sleep 2
    AO=$(appops get com.shafa.markethd REQUEST_INSTALL_PACKAGES 2>/dev/null)
    case "$AO" in
        *allow*) log "SHAFA_APPOP_ALREADY: $AO" ;;
        *)
            SHAFA_APPOP_BAD=1
            TRY2=0
            while [ "$TRY2" -lt 3 ]; do
                TRY2=$((TRY2 + 1))
                { appops set com.shafa.markethd REQUEST_INSTALL_PACKAGES allow; } 2>/dev/null | cat >/dev/null
                log "appops_sent try=$TRY2"
                sleep 1
                AO=$(appops get com.shafa.markethd REQUEST_INSTALL_PACKAGES 2>/dev/null)
                case "$AO" in
                    *allow*) log "SHAFA_APPOP_OK: $AO"; SHAFA_APPOP_BAD=0; break ;;
                    *) log "SHAFA_APPOP_RETRY: ${AO:-空}" ;;
                esac
            done
            if [ "$SHAFA_APPOP_BAD" = 1 ]; then
                log "SHAFA_APPOP_BAD: 回读仍是 ${AO:-空}（3 次重试后仍未生效）"
                FAIL="${FAIL}SHAFA_APPOP "
            fi ;;
    esac
else
    log "SHAFA_SKIP: 本包没有内置沙发管家（可选）"
fi

# ---- 6.5 无障碍回读（按钮 1 的命门，装完能不能自动点就看这里）--------------
A11Y=$(settings get secure enabled_accessibility_services 2>/dev/null)
log "a11y_services=${A11Y:-空}"
case "$A11Y" in
    *"$PKG"*) log "A11Y_OK: 本应用的无障碍服务已在列表里" ;;
    *)        log "A11Y_MISS: 列表里没有本应用（打开一次助手会自愈）" ;;
esac
dumpsys accessibility 2>/dev/null | grep -E 'Bound services|Enabled services|installedServiceCount' | head -3 | while read -r A11YLINE; do
    log "  $A11YLINE"
done

# 沙发这一段失败也要反映到结论里（以前会误报 LITE_OK）
case "$SHAFA_STATE" in
    installed) ;;
    skip) ;;
    *) FAIL="${FAIL}SHAFA " ;;
esac

# ---- 6. 打开助手（首启会自己写无障碍列表）---------------------------------
AM_RC=0
{ am start -n "$ACT" || AM_RC=$?; } 2>&1 | cat >/dev/null
if [ "$AM_RC" = 0 ]; then
    log "OPEN_OK"
else
    log "OPEN_FAIL rc=$AM_RC: 助手没打开（版本没装上的话必然失败）"
fi

# ---- 7. 结论 ---------------------------------------------------------------
log "---- summary ----"
if [ "$MODE" = "all" ]; then
    log "vc=${VCGET:-?}/$VC  wss=$GRANTED  shafa=$SHAFA_STATE"
else
    log "mode=shafa-only  shafa=$SHAFA_STATE"
fi
if [ -z "$FAIL" ]; then
    log "LITE_OK vc=${VCGET:-?}"
    log "=== done $(date) ==="
    cat "$L"
    exit 0
fi
log "LITE_FAIL reason=$FAIL"
log "  处置：INSTALL/VC → 看上面 install-commit 与 dumpsys；WSS → 先确认 APK 里声明了该权限，再手跑一次 pm grant"
log "=== done $(date) ==="
cat "$L"
exit 1
