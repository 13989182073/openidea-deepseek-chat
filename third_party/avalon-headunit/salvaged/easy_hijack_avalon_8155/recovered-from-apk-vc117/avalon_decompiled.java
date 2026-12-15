

// ============================================================
// CLASS Lcn/metty/avalon/ApkProvider;
// ============================================================
package cn.metty.avalon;
public final class ApkProvider extends android.content.ContentProvider {
    static final String APK_TYPE = "application/vnd.android.package-archive";
    private static final java.util.regex.Pattern VERIFIED;

    static ApkProvider()
    {
        cn.metty.avalon.ApkProvider.VERIFIED = java.util.regex.Pattern.compile("[0-9a-f]{64}\\.apk");
        return;
    }

    public ApkProvider()
    {
        return;
    }

    static java.io.File directory(android.content.Context p2)
    {
        return new java.io.File(p2.getCacheDir(), "avalon-updates");
    }

    private java.io.File resolve(android.net.Uri p5)
    {
        java.io.File v0_0 = this.getContext();
        String v1_0 = p5.getPathSegments();
        if ((v0_0 == null) || ((!new StringBuilder().append(v0_0.getPackageName()).append(".update").toString().equals(p5.getAuthority())) || ((v1_0.size() != 1) || (!cn.metty.avalon.ApkProvider.VERIFIED.matcher(((CharSequence) v1_0.get(0))).matches())))) {
            throw new IllegalArgumentException("\u65e0\u6548\u7684\u5b89\u88c5\u5305\u5730\u5740");
        } else {
            return new java.io.File(cn.metty.avalon.ApkProvider.directory(v0_0), ((String) v1_0.get(0)));
        }
    }

    static android.net.Uri uri(android.content.Context p2, java.io.File p3)
    {
        return new android.net.Uri$Builder().scheme("content").authority(new StringBuilder().append(p2.getPackageName()).append(".update").toString()).appendPath(p3.getName()).build();
    }

    public int delete(android.net.Uri p1, String p2, String[] p3)
    {
        throw new UnsupportedOperationException();
    }

    public String getType(android.net.Uri p1)
    {
        this.resolve(p1);
        return "application/vnd.android.package-archive";
    }

    public android.net.Uri insert(android.net.Uri p1, android.content.ContentValues p2)
    {
        throw new UnsupportedOperationException();
    }

    public boolean onCreate()
    {
        return 1;
    }

    public android.os.ParcelFileDescriptor openFile(android.net.Uri p2, String p3)
    {
        if (!"r".equals(p3)) {
            throw new java.io.FileNotFoundException("\u5b89\u88c5\u5305\u4ec5\u4f9b\u8bfb\u53d6");
        } else {
            return android.os.ParcelFileDescriptor.open(this.resolve(p2), 268435456);
        }
    }

    public android.database.Cursor query(android.net.Uri p6, String[] p7, String p8, String[] p9, String p10)
    {
        java.io.File v6_1 = this.resolve(p6);
        p10 = 0;
        if (p7 == null) {
            p7 = new String[2];
            p7[0] = "_display_name";
            p7[1] = "_size";
        }
        android.database.MatrixCursor v1_1 = new android.database.MatrixCursor(p7, 1);
        if (v6_1.isFile()) {
            android.database.MatrixCursor$RowBuilder v0_1 = v1_1.newRow();
            int v2 = p7.length;
            while (p10 < v2) {
                int v3_0 = p7[p10];
                if (!"_display_name".equals(v3_0)) {
                    if (!"_size".equals(v3_0)) {
                        v0_1.add(0);
                    } else {
                        v0_1.add(Long.valueOf(v6_1.length()));
                    }
                } else {
                    v0_1.add("AvalonAssistant.apk");
                }
                p10++;
            }
        }
        return v1_1;
    }

    public int update(android.net.Uri p1, android.content.ContentValues p2, String p3, String[] p4)
    {
        throw new UnsupportedOperationException();
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/AppsNetScreen;
// ============================================================
package cn.metty.avalon;
final class AppsNetScreen {
    private static final String PREF = "netwhitelist";
    private final cn.metty.avalon.MainActivity a;
    private boolean busy;
    private android.widget.LinearLayout list;
    private final Runnable onBack;
    private android.widget.TextView tip;
    private final cn.metty.avalon.UiKit ui;

    AppsNetScreen(cn.metty.avalon.MainActivity p1, cn.metty.avalon.UiKit p2, Runnable p3)
    {
        this.a = p1;
        this.ui = p2;
        this.onBack = p3;
        return;
    }

    static int allowedCount(android.content.Context p6)
    {
        try {
            Exception v6_1 = cn.metty.avalon.AppsNetScreen.record(p6);
            java.util.Iterator v1 = v6_1.keys();
            int v2 = 0;
        } catch (Exception v6) {
            return 0;
        }
        while (v1.hasNext()) {
            int v3_2 = v6_1.optJSONObject(((String) v1.next()));
            if ((v3_2 != 0) && (v3_2.optInt("state", -1) == 1)) {
                v2++;
            }
        }
        return v2;
    }

    private static String describe(org.json.JSONObject p2, String p3, boolean p4)
    {
        int v1 = 1;
        if (p2.optInt("ok") != 1) {
            StringBuilder v3_11 = p2.optString("reason");
            switch (v3_11.hashCode()) {
                case -1335395429:
                    if (!v3_11.equals("denied")) {
                        v1 = -1;
                    } else {
                    }
                    break;
                case -1313911455:
                    if (!v3_11.equals("timeout")) {
                    } else {
                        v1 = 3;
                    }
                    break;
                case -695172596:
                    if (!v3_11.equals("bad_package")) {
                    } else {
                        v1 = 4;
                    }
                    break;
                case -464470423:
                    if (!v3_11.equals("unknown_transaction")) {
                    } else {
                        v1 = 2;
                    }
                    break;
                case 1141778999:
                    if (!v3_11.equals("no_service")) {
                    } else {
                        v1 = 0;
                    }
                    break;
                default:
            }
            switch (v1) {
                case 0:
                    return "\u8fd9\u53f0\u8f66\u6ca1\u6709 DsvGbook \u670d\u52a1\uff08\u65e0\u8054\u7f51\u767d\u540d\u5355\u529f\u80fd\uff09\u3002";
                case 1:
                    return "\u670d\u52a1\u7aef\u62d2\u7edd\u4e86\uff08\u629b\u4e86 SecurityException\uff09\u3002";
                case 2:
                    return "\u670d\u52a1\u4e0d\u8ba4\u4e8b\u52a1 18\uff08\u8fd9\u7248\u63a5\u53e3\u91cc\u6ca1\u6709\u8fd9\u4e2a\u65b9\u6cd5\uff09\u3002";
                case 3:
                    return "8 \u79d2\u6ca1\u56de\u5e94\u3002\u670d\u52a1\u7aef\u53ef\u80fd\u5df2\u7ecf\u505a\u4e86\uff0c\u4e5f\u53ef\u80fd\u5361\u4f4f\u4e86\u3002";
                case 4:
                    return "\u5305\u540d\u683c\u5f0f\u6709\u8bef\u3002";
                default:
                    return new StringBuilder().append("\u8c03\u7528\u5931\u8d25 \u00b7 ").append(p2.optString("message")).toString();
            }
        } else {
            String v2_14;
            if (p4 == null) {
                v2_14 = new StringBuilder().append("\u5df2\u63d0\u4ea4\u53d6\u6d88\u3002\u8bf7\u786e\u8ba4 [").append(p3).append("] \u5df2\u7ecf\u8054\u4e0d\u4e0a\u7f51\u3002").toString();
            } else {
                v2_14 = new StringBuilder().append("\u5df2\u63d0\u4ea4\u3002\u8fd9\u63a5\u53e3\u6ca1\u8fd4\u56de\u503c\uff0c\u8bf7\u6253\u5f00 [").append(p3).append("] \u8bd5\u4e00\u4e0b\u80fd\u4e0d\u80fd\u8054\u7f51\u3002").toString();
            }
            return v2_14;
        }
    }

    static synthetic int lambda$load$0(android.content.pm.PackageManager p0, android.content.pm.ApplicationInfo p1, android.content.pm.ApplicationInfo p2)
    {
        return String.valueOf(p1.loadLabel(p0)).compareToIgnoreCase(String.valueOf(p2.loadLabel(p0)));
    }

    private void load()
    {
        this.list.removeAllViews();
        java.util.Iterator v0_3 = new java.util.ArrayList();
        android.widget.LinearLayout$LayoutParams v1_5 = this.a.getPackageManager();
        android.view.View v2_9 = this.a.getPackageName();
        int v4_1 = v1_5.getInstalledApplications(0).iterator();
        while (v4_1.hasNext()) {
            int v6_5;
            android.widget.LinearLayout v5_4 = ((android.content.pm.ApplicationInfo) v4_1.next());
            int v7_1 = 1;
            if ((v5_4.flags & 1) == 0) {
                v6_5 = 0;
            } else {
                v6_5 = 1;
            }
            if ((v5_4.flags & 128) == 0) {
                v7_1 = 0;
            }
            if (((v6_5 == 0) || (v7_1 != 0)) && ((!v2_9.equals(v5_4.packageName)) && (v5_4.uid != 1000))) {
                v0_3.add(v5_4);
            }
        }
        java.util.Collections.sort(v0_3, new cn.metty.avalon.AppsNetScreen$6(v1_5));
        if (!v0_3.isEmpty()) {
            java.util.Iterator v0_2 = v0_3.iterator();
            while (v0_2.hasNext()) {
                this.list.addView(this.row(((android.content.pm.ApplicationInfo) v0_2.next()), v1_5), new android.widget.LinearLayout$LayoutParams(-1, -2));
            }
            return;
        } else {
            int v7_0 = this.ui.text("\u6ca1\u6709\u627e\u5230\u53ef\u4ee5\u8bbe\u7f6e\u8054\u7f51\u7684\u7b2c\u4e09\u65b9\u5e94\u7528", 1097859072, this.ui.muted);
            v7_0.setGravity(17);
            this.ui.pad(v7_0, 0, 40, 0, 0);
            this.list.addView(v7_0, new android.widget.LinearLayout$LayoutParams(-1, -2));
            return;
        }
    }

    private void openMenu(android.content.pm.ApplicationInfo p4, String p5, android.content.pm.PackageManager p6)
    {
        android.app.AlertDialog$Builder v4_3 = String.valueOf(p4.loadLabel(p6));
        new android.app.AlertDialog$Builder(this.a).setTitle(v4_3).setItems(new String[] {"\u5141\u8bb8\u8054\u7f51\uff08\u63d0\u4ea4\u767d\u540d\u5355\uff09", "\u53d6\u6d88\u8054\u7f51\uff08\u79fb\u51fa\u767d\u540d\u5355\uff09", "\u91cd\u65b0\u63d0\u4ea4\uff08\u5148 0 \u518d 1\uff09", "\u5173\u95ed"}), new cn.metty.avalon.AppsNetScreen$2(this, p5, v4_3)).show();
        return;
    }

    private static android.content.SharedPreferences prefs(android.content.Context p2)
    {
        return p2.getApplicationContext().getSharedPreferences("avalon", 0);
    }

    private static org.json.JSONObject record(android.content.Context p3)
    {
        try {
            return new org.json.JSONObject(cn.metty.avalon.AppsNetScreen.prefs(p3).getString("netwhitelist", "{}"));
        } catch (org.json.JSONObject v3) {
            return new org.json.JSONObject();
        }
    }

    private static void remember(android.content.Context p10, org.json.JSONObject p11, boolean p12)
    {
        String v4_1 = p11.optString("pkg");
        if (!v4_1.isEmpty()) {
            org.json.JSONObject v5_0 = cn.metty.avalon.AppsNetScreen.record(p10);
            org.json.JSONObject v6_0 = v5_0.optJSONObject(v4_1);
            if (v6_0 == null) {
                v6_0 = new org.json.JSONObject();
            }
            try {
                v6_0.put("ok", p11.optInt("ok"));
                v6_0.put("time", System.currentTimeMillis());
                v6_0.put("reason", p11.optString("reason", ""));
                v6_0.put("message", p11.optString("message", ""));
                int v0_1 = 1;
            } catch (String v11) {
                cn.metty.avalon.AppsNetScreen.prefs(p10).edit().putString("netwhitelist", v5_0.toString()).apply();
                return;
            }
            if (p11.optInt("ok") == 1) {
                if (p12 == null) {
                    v0_1 = 0;
                } else {
                }
                v6_0.put("state", v0_1);
            }
            v5_0.put(v4_1, v6_0);
            cn.metty.avalon.AppsNetScreen.prefs(p10).edit().putString("netwhitelist", v5_0.toString()).apply();
            return;
        } else {
            return;
        }
    }

    private void resubmit(String p4, String p5)
    {
        if (!this.busy) {
            this.busy = 1;
            this.tip.setText(new StringBuilder().append("\u91cd\u65b0\u63d0\u4ea4\uff08\u5148 0 \u518d 1\uff09\u2026 ").append(p5).toString());
            cn.metty.avalon.GbookNetWhitelist.operate(p4, 0, new cn.metty.avalon.AppsNetScreen$3(this, p5, p4));
            return;
        } else {
            this.tip.setText("\u4e0a\u4e00\u6b21\u63d0\u4ea4\u8fd8\u5728\u8fdb\u884c\u4e2d\uff0c\u8bf7\u7a0d\u5019\u2026");
            return;
        }
    }

    private android.view.View row(android.content.pm.ApplicationInfo p10, android.content.pm.PackageManager p11)
    {
        String v1 = p10.packageName;
        android.widget.LinearLayout v3 = this.ui.card();
        this.ui.pad(v3, 16, 12, 16, 12);
        int v2_0 = this.ui.row();
        v2_0.setGravity(16);
        int v4_1 = new android.widget.ImageView(this.a);
        try {
            v4_1.setImageDrawable(p10.loadIcon(p11));
        } catch (cn.metty.avalon.AppsNetScreen$4 v0) {
        }
        v2_0.addView(v4_1, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1110441984), this.ui.dp(1110441984)));
        this.ui.gap(v2_0, 14);
        cn.metty.avalon.AppsNetScreen$4 v0_11 = this.ui.col();
        v0_11.addView(this.ui.bold(String.valueOf(p10.loadLabel(p11)), 1099956224, this.ui.ink));
        v0_11.addView(this.ui.text(v1, 1094713344, this.ui.muted));
        v2_0.addView(v0_11, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        this.ui.gap(v2_0, 10);
        cn.metty.avalon.AppsNetScreen$4 v0_14 = this.ui.bold("", 1096810496, this.ui.muted);
        v0_14.setGravity(17);
        v2_0.addView(v0_14);
        v3.addView(v2_0, new android.widget.LinearLayout$LayoutParams(-1, -2));
        int v2_3 = cn.metty.avalon.AppsNetScreen.stateOf(this.a, v1);
        if (v2_3 != 1) {
            if (v2_3 != 0) {
                v0_14.setText("\u672a\u5904\u7406");
                v0_14.setTextColor(this.ui.muted);
            } else {
                v0_14.setText("\u5df2\u63d0\u4ea4\u53d6\u6d88");
                v0_14.setTextColor(this.ui.warn);
            }
        } else {
            v0_14.setText("\u5df2\u63d0\u4ea4\u5141\u8bb8");
            v0_14.setTextColor(this.ui.ok);
        }
        v3.setLongClickable(1);
        v3.setOnLongClickListener(new cn.metty.avalon.AppsNetScreen$4(this, p10, v1, p11));
        this.ui.space(this.list, 10);
        return v3;
    }

    static int stateOf(android.content.Context p1, String p2)
    {
        int v0 = -1;
        try {
            Exception v1_2 = cn.metty.avalon.AppsNetScreen.record(p1).optJSONObject(p2);
        } catch (Exception v1) {
            return v0;
        }
        if (v1_2 != null) {
            v0 = v1_2.optInt("state", -1);
        }
        return v0;
    }

    private void submit(String p4, String p5, boolean p6)
    {
        if (!this.busy) {
            String v2_0;
            this.busy = 1;
            cn.metty.avalon.AppsNetScreen$1 v0_4 = this.tip;
            StringBuilder vtmp1 = new StringBuilder().append("\u63d0\u4ea4\u4e2d\u2026 ");
            if (!p6) {
                v2_0 = "\u53d6\u6d88\u8054\u7f51 ";
            } else {
                v2_0 = "\u5141\u8bb8\u8054\u7f51 ";
            }
            v0_4.setText(vtmp1.append(v2_0).append(p5).toString());
            cn.metty.avalon.GbookNetWhitelist.operate(p4, p6, new cn.metty.avalon.AppsNetScreen$1(this, p6, p5));
            return;
        } else {
            this.tip.setText("\u4e0a\u4e00\u6b21\u63d0\u4ea4\u8fd8\u5728\u8fdb\u884c\u4e2d\uff0c\u8bf7\u7a0d\u5019\u2026");
            return;
        }
    }

    android.view.View build()
    {
        android.widget.LinearLayout v0_1 = this.ui.col();
        v0_1.setBackgroundColor(this.ui.bg);
        v0_1.setFocusableInTouchMode(1);
        android.widget.LinearLayout$LayoutParams v3_0 = this.ui.row();
        this.ui.pad(v3_0, 14, 12, 20, 6);
        android.widget.LinearLayout v1_2 = this.ui.bold("\u2039", 1105199104, this.ui.ink);
        v1_2.setGravity(17);
        v1_2.setContentDescription("\u8fd4\u56de");
        v1_2.setBackground(this.ui.round(this.ui.panelAlt, this.ui.line, 1094713344));
        this.ui.press(v1_2);
        v1_2.setOnClickListener(new cn.metty.avalon.AppsNetScreen$0(this));
        v3_0.addView(v1_2, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1111490560), this.ui.dp(1110441984)));
        this.ui.gap(v3_0, 14);
        v3_0.addView(this.ui.bold("\u5e94\u7528\u8054\u7f51\u8bbe\u7f6e", 1103101952, this.ui.ink));
        v0_1.addView(v3_0, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.tip = this.ui.text("\u957f\u6309\u4efb\u610f\u5e94\u7528 \u2192 \u63d0\u4ea4\u8f66\u673a\u8054\u7f51\u767d\u540d\u5355\uff08\u653e\u884c\u5b83\u8054\u7f51\uff09", 1096810496, this.ui.muted);
        this.ui.pad(this.tip, 20, 2, 20, 6);
        v0_1.addView(this.tip, new android.widget.LinearLayout$LayoutParams(-1, -2));
        android.widget.LinearLayout v6_5 = this.ui.scroller(v0_1);
        this.ui.pad(v6_5, 14, 4, 14, 16);
        this.list = this.ui.col();
        v6_5.addView(this.list, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.load();
        return v0_1;
    }

    synthetic void lambda$build$0$cn-metty-avalon-AppsNetScreen(android.view.View p1)
    {
        this.onBack.run();
        return;
    }

    synthetic void lambda$openMenu$0$cn-metty-avalon-AppsNetScreen(String p1, String p2, android.content.DialogInterface p3, int p4)
    {
        if (p4 != 0) {
            if (p4 != 1) {
                if (p4 == 2) {
                    this.resubmit(p1, p2);
                }
            } else {
                this.submit(p1, p2, 0);
            }
        } else {
            this.submit(p1, p2, 1);
        }
        return;
    }

    synthetic void lambda$resubmit$0$cn-metty-avalon-AppsNetScreen(String p3, String p4, org.json.JSONObject p5)
    {
        if (p5.optInt("ok") == 1) {
            cn.metty.avalon.GbookNetWhitelist.operate(p4, 1, new cn.metty.avalon.AppsNetScreen$5(this, p3));
            return;
        } else {
            this.busy = 0;
            this.tip.setText(cn.metty.avalon.AppsNetScreen.describe(p5, p3, 0));
            return;
        }
    }

    synthetic void lambda$resubmit$1$cn-metty-avalon-AppsNetScreen(String p3, org.json.JSONObject p4)
    {
        this.busy = 0;
        cn.metty.avalon.AppsNetScreen.remember(this.a, p4, 1);
        this.tip.setText(cn.metty.avalon.AppsNetScreen.describe(p4, p3, 1));
        this.load();
        return;
    }

    synthetic boolean lambda$row$0$cn-metty-avalon-AppsNetScreen(android.content.pm.ApplicationInfo p1, String p2, android.content.pm.PackageManager p3, android.view.View p4)
    {
        this.openMenu(p1, p2, p3);
        return 1;
    }

    synthetic void lambda$submit$0$cn-metty-avalon-AppsNetScreen(boolean p2, String p3, org.json.JSONObject p4)
    {
        this.busy = 0;
        cn.metty.avalon.AppsNetScreen.remember(this.a, p4, p2);
        this.tip.setText(cn.metty.avalon.AppsNetScreen.describe(p4, p3, p2));
        this.load();
        return;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/AutoDrive;
// ============================================================
package cn.metty.avalon;
final class AutoDrive implements java.lang.Runnable {
    static final String CMD = "sh /sdcard/c2/fw.sh";
    static final String ENG_MAIN = "com.desaysv.dsvengmode.activity.MainActivity";
    static final String ENG_PKG = "com.desaysv.dsvengmode";
    private final cn.metty.avalon.AutoService s;

    AutoDrive(cn.metty.avalon.AutoService p1)
    {
        this.s = p1;
        return;
    }

    static boolean awaitHome(long p4)
    {
        long v0 = 0;
        while ((v0 < p4) && (!cn.metty.avalon.MainActivity.visible)) {
            cn.metty.avalon.AutoDrive.sleep(150);
            v0 += 150;
        }
        return cn.metty.avalon.MainActivity.visible;
    }

    private String backByKeys()
    {
        String v0_0 = 0;
        while ((v0_0 < 2) && (!cn.metty.avalon.MainActivity.visible)) {
            this.s.performGlobalAction(1);
            if (!cn.metty.avalon.AutoDrive.awaitHome(900)) {
                v0_0++;
            } else {
                return new StringBuilder().append("\u5df2\u56de\u5230\u52a9\u624b\uff08\u8fd4\u56de\u952e\u00d7").append((v0_0 + 1)).append("\uff09").toString();
            }
        }
        if (cn.metty.avalon.MainActivity.visible) {
            return "\u5df2\u56de\u5230\u52a9\u624b";
        } else {
            String v0_3;
            this.s.performGlobalAction(2);
            if (!cn.metty.avalon.AutoDrive.awaitHome(700)) {
                v0_3 = "\u672a\u80fd\u81ea\u52a8\u8fd4\u56de\uff1a\u5df2\u6309\u684c\u9762\u952e\uff0c\u8bf7\u5728\u684c\u9762\u70b9\u52a9\u624b\u56fe\u6807";
            } else {
                v0_3 = "\u5df2\u56de\u5230\u52a9\u624b\uff08\u684c\u9762\u952e\uff09";
            }
            return v0_3;
        }
    }

    static android.view.accessibility.AccessibilityNodeInfo byId(cn.metty.avalon.AutoService p3, String p4)
    {
        android.view.accessibility.AccessibilityNodeInfo v3_1 = cn.metty.avalon.AutoDrive.root(p3);
        android.view.accessibility.AccessibilityNodeInfo v0 = 0;
        if (v3_1 != null) {
            try {
                android.view.accessibility.AccessibilityNodeInfo v3_2 = v3_1.findAccessibilityNodeInfosByViewId(new StringBuilder().append("com.desaysv.dsvengmode:id/").append(p4).toString());
            } catch (android.view.accessibility.AccessibilityNodeInfo v3) {
                return 0;
            }
            if (v3_2 != null) {
                if (!v3_2.isEmpty()) {
                    v0 = ((android.view.accessibility.AccessibilityNodeInfo) v3_2.get(0));
                } else {
                }
            }
            return v0;
        } else {
            return 0;
        }
    }

    static android.view.accessibility.AccessibilityNodeInfo byText(cn.metty.avalon.AutoService p4, String p5)
    {
        android.view.accessibility.AccessibilityNodeInfo v4_1 = cn.metty.avalon.AutoDrive.root(p4);
        android.view.accessibility.AccessibilityNodeInfo v0 = 0;
        if (v4_1 != null) {
            try {
                android.view.accessibility.AccessibilityNodeInfo v4_4 = v4_1.findAccessibilityNodeInfosByText(p5);
            } catch (android.view.accessibility.AccessibilityNodeInfo v4) {
                return 0;
            }
            if (v4_4 != null) {
                java.util.Iterator v1 = v4_4.iterator();
                while (v1.hasNext()) {
                    android.view.accessibility.AccessibilityNodeInfo v2_2 = ((android.view.accessibility.AccessibilityNodeInfo) v1.next());
                    if ((v2_2.getText() == null) || (!p5.equals(v2_2.getText().toString()))) {
                    } else {
                        return v2_2;
                    }
                }
                if (!v4_4.isEmpty()) {
                    v0 = ((android.view.accessibility.AccessibilityNodeInfo) v4_4.get(0));
                } else {
                }
                return v0;
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static boolean click(android.view.accessibility.AccessibilityNodeInfo p3)
    {
        if (p3) {
            try {
                if (!p3.isClickable()) {
                    boolean v3_3 = p3.getParent();
                    if ((!v3_3) || (!v3_3.isClickable())) {
                        return 0;
                    } else {
                        return v3_3.performAction(16);
                    }
                } else {
                    return p3.performAction(16);
                }
            } catch (boolean v3) {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static android.view.accessibility.AccessibilityNodeInfo firstOfClass(android.view.accessibility.AccessibilityNodeInfo p3, String p4)
    {
        if (p3 != null) {
            if (!p4.equals(p3.getClassName())) {
                int v1_0 = 0;
                while (v1_0 < p3.getChildCount()) {
                    android.view.accessibility.AccessibilityNodeInfo v2_1 = cn.metty.avalon.AutoDrive.firstOfClass(p3.getChild(v1_0), p4);
                    if (v2_1 == null) {
                        v1_0++;
                    } else {
                        return v2_1;
                    }
                }
                return 0;
            } else {
                return p3;
            }
        } else {
            return 0;
        }
    }

    static android.view.accessibility.AccessibilityNodeInfo firstScrollable(android.view.accessibility.AccessibilityNodeInfo p3)
    {
        if (p3 != null) {
            if ((!p3.isScrollable()) || (p3.getChildCount() <= 0)) {
                int v1_0 = 0;
                while (v1_0 < p3.getChildCount()) {
                    android.view.accessibility.AccessibilityNodeInfo v2_2 = cn.metty.avalon.AutoDrive.firstScrollable(p3.getChild(v1_0));
                    if (v2_2 == null) {
                        v1_0++;
                    } else {
                        return v2_2;
                    }
                }
                return 0;
            } else {
                return p3;
            }
        } else {
            return 0;
        }
    }

    static android.view.accessibility.AccessibilityNodeInfo root(cn.metty.avalon.AutoService p0)
    {
        try {
            return p0.getRootInActiveWindow();
        } catch (int v0) {
            return 0;
        }
    }

    static void sleep(long p0)
    {
        try {
            Thread.sleep(p0);
        } catch (InterruptedException v0) {
        }
        return;
    }

    static String textOf(android.view.accessibility.AccessibilityNodeInfo p1)
    {
        if ((p1 != null) && (p1.getText() != null)) {
            String v1_2 = p1.getText().toString();
        } else {
            v1_2 = "";
        }
        return v1_2;
    }

    public void run()
    {
        String v0_1 = new StringBuilder();
        try {
            if (cn.metty.avalon.FwScripts.ensure(this.s)) {
                cn.metty.avalon.FwScripts.clearResult();
                this.s.startActivity(new android.content.Intent().setClassName("com.desaysv.dsvengmode", "com.desaysv.dsvengmode.activity.MainActivity").addFlags(268435456));
                v0_1.append("\u5df2\u6253\u5f00\u5de5\u7a0b\u6a21\u5f0f");
                String v2_10 = 0;
                Class v4_9 = 0;
                StringBuilder v3_11 = 0;
                while ((v3_11 < 24) && (v4_9 == null)) {
                    cn.metty.avalon.AutoDrive.sleep(500);
                    v4_9 = cn.metty.avalon.AutoDrive.byText(this.s, "\u4ee5\u592a\u7f51\u68c0\u6d4b");
                    if (v4_9 == null) {
                        String v5_8 = cn.metty.avalon.AutoDrive.firstScrollable(cn.metty.avalon.AutoDrive.root(this.s));
                        if (v5_8 != null) {
                            v5_8.performAction(4096);
                        }
                    }
                    v3_11++;
                }
                if (v4_9 == null) {
                    throw new Exception("\u83dc\u5355\u91cc\u6ca1\u627e\u5230\u300c\u4ee5\u592a\u7f51\u68c0\u6d4b\u300d");
                } else {
                    if (!cn.metty.avalon.AutoDrive.click(v4_9)) {
                        throw new Exception("\u70b9\u300c\u4ee5\u592a\u7f51\u68c0\u6d4b\u300d\u5931\u8d25");
                    } else {
                        v0_1.append("\uff1b\u5df2\u70b9\u83dc\u5355\u9879");
                        StringBuilder v3_10 = 0;
                        while ((v3_10 < 16) && (v2_10 == null)) {
                            cn.metty.avalon.AutoDrive.sleep(500);
                            v2_10 = cn.metty.avalon.AutoDrive.byId(this.s, "et_input");
                            if (v2_10 == null) {
                                v2_10 = cn.metty.avalon.AutoDrive.firstOfClass(cn.metty.avalon.AutoDrive.root(this.s), "android.widget.EditText");
                            }
                            v3_10++;
                        }
                        if (v2_10 == null) {
                            throw new Exception("\u63a7\u5236\u53f0\u6ca1\u51fa\u73b0");
                        } else {
                            StringBuilder v3_21 = new android.os.Bundle();
                            v3_21.putCharSequence("ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE", "sh /sdcard/c2/fw.sh");
                            String v2_23 = v2_10.performAction(2097152, v3_21);
                            cn.metty.avalon.AutoDrive.sleep(300);
                            v0_1.append("\uff1b\u586b\u547d\u4ee4=").append(v2_23).append(" \u5185\u5bb9=").append(cn.metty.avalon.AutoDrive.textOf(cn.metty.avalon.AutoDrive.byId(this.s, "et_input")));
                            String v2_28 = cn.metty.avalon.AutoDrive.byId(this.s, "btn_run");
                            if (v2_28 == null) {
                                v2_28 = cn.metty.avalon.AutoDrive.byText(this.s, "\u8fd0\u884c");
                            }
                            String v2_30 = cn.metty.avalon.AutoDrive.click(v2_28);
                            v0_1.append("\uff1b\u70b9\u8fd0\u884c=").append(v2_30);
                            StringBuilder v3_8 = "";
                            Class v4_6 = 0;
                            while ((v4_6 < 40) && (v3_8.isEmpty())) {
                                cn.metty.avalon.AutoDrive.sleep(500);
                                v3_8 = cn.metty.avalon.FwScripts.readResult();
                                v4_6++;
                            }
                            String v5_2;
                            Class v4_1 = v0_1.append("\uff1b\u7ed3\u679c=");
                            if (!v3_8.isEmpty()) {
                                v5_2 = v3_8;
                            } else {
                                v5_2 = "\u65e0\u56de\u4f20";
                            }
                            v4_1.append(v5_2).append(" \u00b7 ").append(cn.metty.avalon.FwScripts.describe(v3_8));
                            if (v2_30 == null) {
                                v0_1.append("\uff08\u672a\u70b9\u5230\u8fd0\u884c\u6309\u94ae\uff0c\u7ed3\u679c\u53ef\u80fd\u6765\u81ea\u4e0a\u4e00\u6b21\uff09");
                            }
                            cn.metty.avalon.AutoDrive.sleep(1200);
                            try {
                                String v2_8;
                                this.s.startActivity(new android.content.Intent(this.s, cn.metty.avalon.MainActivity).addFlags(805306368));
                            } catch (String v2) {
                                v2_8 = this.backByKeys();
                                v0_1.append("\uff1b").append(v2_8);
                            }
                            if (!cn.metty.avalon.AutoDrive.awaitHome(900)) {
                                v2_8 = this.backByKeys();
                            } else {
                                v2_8 = "\u5df2\u56de\u5230\u52a9\u624b";
                            }
                        }
                    }
                }
            } else {
                v0_1.append("\u811a\u672c\u5199\u5165\u5931\u8d25\uff08\u68c0\u67e5\u5b58\u50a8\u6743\u9650\uff09");
            }
        } catch (String v2_13) {
            try {
                v0_1.append("\uff1b\u5f02\u5e38: ").append(v2_13);
            } catch (String v0_2) {
                cn.metty.avalon.AutoService.running = 0;
                throw v0_2;
            }
        }
        cn.metty.avalon.AutoService.running = 0;
        cn.metty.avalon.AutoService.publish(v0_1.toString());
        return;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/AutoService;
// ============================================================
package cn.metty.avalon;
public class AutoService extends android.accessibilityservice.AccessibilityService {
    static volatile cn.metty.avalon.AutoService inst;
    static volatile String notice;
    static volatile long noticeAt;
    static volatile boolean pendingKick;
    static volatile boolean running;
    private android.os.Handler handler;

    static AutoService()
    {
        cn.metty.avalon.AutoService.inst = 0;
        cn.metty.avalon.AutoService.running = 0;
        cn.metty.avalon.AutoService.pendingKick = 0;
        cn.metty.avalon.AutoService.notice = "";
        cn.metty.avalon.AutoService.noticeAt = 0;
        return;
    }

    public AutoService()
    {
        return;
    }

    static boolean back()
    {
        RuntimeException v0_0 = cn.metty.avalon.AutoService.inst;
        if (v0_0 != null) {
            try {
                return v0_0.performGlobalAction(1);
            } catch (RuntimeException v0) {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static boolean home()
    {
        RuntimeException v0_0 = cn.metty.avalon.AutoService.inst;
        if (v0_0 != null) {
            try {
                return v0_0.performGlobalAction(2);
            } catch (RuntimeException v0) {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static String kick(android.content.Context p4)
    {
        if ((cn.metty.avalon.AutoService.inst == null) || (!cn.metty.avalon.AutoService.running)) {
            if (cn.metty.avalon.AutoService.inst == null) {
                if (!cn.metty.avalon.SelfEnable.secure(p4)) {
                    cn.metty.avalon.AutoService.openEngMode(p4);
                    return "\u672c\u673a\u8fd8\u6ca1\u6709\u300c\u94a5\u5319\u300d\uff1a\u5df2\u6253\u5f00\u5de5\u7a0b\u6a21\u5f0f\uff0c\u8bf7\u5728\u300c\u4ee5\u592a\u7f51\u68c0\u6d4b\u300d\u91cc\u8dd1\u4e00\u6b21 sh /sdcard/c2/install.sh\uff08\u4e00\u6b21\u6388\u6743\u6c38\u4e45\u751f\u6548\uff09\uff0c\u56de\u6765\u518d\u70b9\u3002";
                } else {
                    boolean v0_1 = cn.metty.avalon.SelfEnable.accessibility(p4);
                    String v1_4 = new StringBuilder().append(p4.getPackageName()).append("/cn.metty.avalon.AutoService").toString();
                    if (v0_1) {
                        if ((cn.metty.avalon.AutoService.inst != null) || (!v0_1.contains(v1_4))) {
                            cn.metty.avalon.AutoService.pendingKick = 1;
                            return "\u5df2\u81ea\u884c\u5f00\u542f\u300c\u5b88\u62a4\u81ea\u542f\u300d\u65e0\u969c\u788d\u901a\u9053\uff0c\u51e0\u79d2\u540e\u81ea\u52a8\u6267\u884c\u3002";
                        } else {
                            cn.metty.avalon.AutoService.pendingKick = 1;
                            cn.metty.avalon.SelfEnable.rebindAccessibility(p4, v1_4);
                            return "\u65e0\u969c\u788d\u5f00\u5173\u662f\u5f00\u7684\u4f46\u7cfb\u7edf\u6ca1\u6302\u4e0a\uff1a\u5df2\u5f3a\u5236\u89e6\u53d1\u91cd\u6302\uff0c\u51e0\u79d2\u540e\u81ea\u52a8\u6267\u884c\u3002";
                        }
                    } else {
                        cn.metty.avalon.AutoService.openEngMode(p4);
                        return "\u94a5\u5319\u5728\uff0c\u4f46\u65e0\u969c\u788d\u5217\u8868\u5199\u5165\u88ab\u7cfb\u7edf\u62d2\u7edd\uff1a\u5df2\u6253\u5f00\u5de5\u7a0b\u6a21\u5f0f\uff0c\u8bf7\u624b\u8dd1 sh /sdcard/c2/fw.sh\u3002";
                    }
                }
            } else {
                cn.metty.avalon.AutoService.startDrive();
                return "\u5df2\u5f00\u59cb\u81ea\u52a8\u8fdb\u5165\u5de5\u7a0b\u6a21\u5f0f\u6267\u884c\u5173\u95ed\u9632\u706b\u5899\uff0c\u7ea6\u5341\u79d2\u540e\u81ea\u52a8\u56de\u5230\u52a9\u624b\u3002";
            }
        } else {
            return "\u4e0a\u4e00\u6b21\u81ea\u52a8\u6267\u884c\u8fd8\u5728\u8fdb\u884c\u4e2d\uff0c\u8bf7\u7a0d\u5019\u518d\u70b9\u3002";
        }
    }

    static synthetic void lambda$onServiceConnected$0()
    {
        if ((cn.metty.avalon.AutoService.inst != null) && (!cn.metty.avalon.AutoService.running)) {
            cn.metty.avalon.AutoService.startDrive();
        }
        return;
    }

    static void openEngMode(android.content.Context p3)
    {
        android.content.Intent v0_1 = p3.getPackageManager().getLaunchIntentForPackage("com.desaysv.dsvengmode");
        if (v0_1 == null) {
            v0_1 = new android.content.Intent();
            v0_1.setClassName("com.desaysv.dsvengmode", "com.desaysv.dsvengmode.activity.MainActivity");
        }
        v0_1.addFlags(268435456);
        try {
            p3.startActivity(v0_1);
        } catch (RuntimeException v3) {
        }
        return;
    }

    static void publish(String p2)
    {
        if (p2 == null) {
            p2 = "";
        }
        cn.metty.avalon.AutoService.notice = p2;
        cn.metty.avalon.AutoService.noticeAt = System.currentTimeMillis();
        return;
    }

    private static void startDrive()
    {
        cn.metty.avalon.AutoService.running = 1;
        cn.metty.avalon.AutoService.notice = "\u6b63\u5728\u81ea\u52a8\u6267\u884c\u2026";
        cn.metty.avalon.AutoService.noticeAt = System.currentTimeMillis();
        new Thread(new cn.metty.avalon.AutoDrive(cn.metty.avalon.AutoService.inst)).start();
        return;
    }

    public void onAccessibilityEvent(android.view.accessibility.AccessibilityEvent p1)
    {
        return;
    }

    public void onDestroy()
    {
        cn.metty.avalon.AutoService.inst = 0;
        super.onDestroy();
        return;
    }

    public void onInterrupt()
    {
        return;
    }

    protected void onServiceConnected()
    {
        super.onServiceConnected();
        cn.metty.avalon.AutoService.inst = this;
        this.handler = new android.os.Handler(android.os.Looper.getMainLooper());
        if (cn.metty.avalon.AutoService.pendingKick) {
            cn.metty.avalon.AutoService.pendingKick = 0;
            this.handler.postDelayed(new cn.metty.avalon.AutoService$0(), 3000);
        }
        return;
    }

    public boolean onUnbind(android.content.Intent p2)
    {
        cn.metty.avalon.AutoService.inst = 0;
        return super.onUnbind(p2);
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/FwScripts;
// ============================================================
package cn.metty.avalon;
final class FwScripts {
    private static final String ASSET = "scripts/fw.sh";
    static final String DIR = "/sdcard/c2";
    static final String RESULT = "/sdcard/c2d/fw_result";
    static final String SCRIPT = "/sdcard/c2/fw.sh";
    static final String STATE = "/sdcard/c2d";

    private FwScripts()
    {
        return;
    }

    private static String asset(android.content.Context p4)
    {
        try {
            Throwable v4_4 = p4.getAssets().open("scripts/fw.sh");
            try {
                byte[] v0_4 = new java.io.ByteArrayOutputStream();
                String v1_3 = new byte[8192];
            } catch (byte[] v0_2) {
                if (v4_4 != null) {
                    try {
                        v4_4.close();
                    } catch (Throwable v4_2) {
                        v0_2.addSuppressed(v4_2);
                    }
                }
                throw v0_2;
            }
            while(true) {
                java.nio.charset.Charset v2_0 = v4_4.read(v1_3);
                if (v2_0 == -1) {
                    break;
                }
                v0_4.write(v1_3, 0, v2_0);
            }
            String v1_1 = new String(v0_4.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
            if (v4_4 != null) {
                v4_4.close();
            }
            return v1_1;
        } catch (Throwable v4) {
            return 0;
        }
    }

    static void clearResult()
    {
        try {
            new java.io.File("/sdcard/c2d/fw_result").delete();
        } catch (RuntimeException v0) {
        }
        return;
    }

    static String describe(String p3)
    {
        if ((p3 != null) && (!p3.isEmpty())) {
            if ((!"204".equals(p3)) && (!"200".equals(p3))) {
                if ((!"301".equals(p3)) && (!"302".equals(p3))) {
                    if (!"000".equals(p3)) {
                        return new StringBuilder().append("\u672a\u653e\u884c\uff1aHTTP ").append(p3).toString();
                    } else {
                        return "\u672a\u653e\u884c\uff1a\u63a2\u6d4b\u8d85\u65f6\uff08\u9632\u706b\u5899\u4ecd\u5728\uff0c\u6216\u672c\u673a\u65e0\u7f51\uff09";
                    }
                } else {
                    return new StringBuilder().append("\u5916\u7f51\u5df2\u901a\uff08HTTP ").append(p3).append("\uff09").toString();
                }
            } else {
                return new StringBuilder().append("\u5916\u7f51\u5df2\u901a\uff08HTTP ").append(p3).append("\uff09").toString();
            }
        } else {
            return "\u63a7\u5236\u53f0\u6ca1\u6709\u56de\u4f20\u7ed3\u679c";
        }
    }

    static boolean ensure(android.content.Context p5)
    {
        try {
            java.io.File v2_11 = new java.io.File("/sdcard/c2");
        } catch (Throwable v5) {
            return 0;
        } catch (Throwable v5) {
            return 0;
        }
        if ((v2_11.isDirectory()) || ((v2_11.mkdirs()) || (v2_11.isDirectory()))) {
            java.io.File v2_2 = new java.io.File("/sdcard/c2d");
            if ((v2_2.isDirectory()) || ((v2_2.mkdirs()) || (v2_2.isDirectory()))) {
                Throwable v5_1 = cn.metty.avalon.FwScripts.asset(p5);
                if (v5_1 != null) {
                    if (!v5_1.equals(cn.metty.avalon.FwScripts.read(new java.io.File("/sdcard/c2/fw.sh")))) {
                        java.io.File v2_10 = new java.io.File("/sdcard/c2/fw.sh");
                        Throwable v0_2 = new java.io.FileOutputStream(v2_10);
                        try {
                            v0_2.write(v5_1.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                        } catch (Throwable v5_3) {
                            try {
                                v0_2.close();
                            } catch (Throwable v0_3) {
                                v5_3.addSuppressed(v0_3);
                            }
                            throw v5_3;
                        }
                        v0_2.close();
                        v2_10.setReadable(1, 0);
                        return 1;
                    } else {
                        return 1;
                    }
                } else {
                    return 0;
                }
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static boolean reachable(String p1)
    {
        if ((!"204".equals(p1)) && ((!"200".equals(p1)) && ((!"301".equals(p1)) && (!"302".equals(p1))))) {
            int v1_2 = 0;
        } else {
            v1_2 = 1;
        }
        return v1_2;
    }

    private static String read(java.io.File p5)
    {
        if (p5.isFile()) {
            try {
                Throwable v0_3 = new java.io.FileInputStream(p5);
                try {
                    byte[] v5_4 = new java.io.ByteArrayOutputStream();
                    String v2_3 = new byte[4096];
                } catch (byte[] v5_2) {
                    try {
                        v0_3.close();
                    } catch (Throwable v0_1) {
                        v5_2.addSuppressed(v0_1);
                    }
                    throw v5_2;
                }
                while(true) {
                    java.nio.charset.Charset v3_0 = v0_3.read(v2_3);
                    if (v3_0 == -1) {
                        break;
                    }
                    v5_4.write(v2_3, 0, v3_0);
                }
                String v2_1 = new String(v5_4.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
                v0_3.close();
                return v2_1;
            } catch (byte[] v5) {
                return 0;
            } catch (byte[] v5) {
                return 0;
            }
        } else {
            return 0;
        }
    }

    static String readResult()
    {
        String v0_3;
        String v0_2 = cn.metty.avalon.FwScripts.read(new java.io.File("/sdcard/c2d/fw_result"));
        if (v0_2 != null) {
            v0_3 = v0_2.trim();
        } else {
            v0_3 = "";
        }
        return v0_3;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/GbookNetWhitelist;
// ============================================================
package cn.metty.avalon;
final class GbookNetWhitelist {
    static final String DESCRIPTOR = "com.desaysv.gbook.IGbookManager";
    private static final java.util.concurrent.ExecutorService IPC = None;
    private static final android.os.Handler MAIN = None;
    static final String SERVICE = "sv_gbook_service";
    static final String TAG = "AvalonGbook";
    private static final long TIMEOUT_MS = 8000;
    static final int TRANSACTION_OPERATE_WHITELIST = 18;

    static GbookNetWhitelist()
    {
        cn.metty.avalon.GbookNetWhitelist.MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
        cn.metty.avalon.GbookNetWhitelist.IPC = java.util.concurrent.Executors.newSingleThreadExecutor();
        return;
    }

    private GbookNetWhitelist()
    {
        return;
    }

    private static void deliver(java.util.concurrent.atomic.AtomicBoolean p2, cn.metty.avalon.GbookNetWhitelist$Report p3, org.json.JSONObject p4)
    {
        String v0_0 = 0;
        if (p2.compareAndSet(0, 1)) {
            if (p4.optInt("ok") == 1) {
                v0_0 = 1;
            }
            String v0_2;
            String v2_10 = new StringBuilder().append("GbookNetWhitelist pkg=").append(p4.optString("pkg")).append(" enable=").append(p4.optInt("enable")).append(" ok=").append(v0_0).append(" reason=");
            if (v0_0 == null) {
                v0_2 = p4.optString("reason");
            } else {
                v0_2 = "-";
            }
            android.util.Log.i("AvalonGbook", v2_10.append(v0_2).append(" message=").append(p4.optString("message", "")).toString());
            p3.accept(p4);
            return;
        } else {
            return;
        }
    }

    static synthetic void lambda$operate$0(java.util.concurrent.atomic.AtomicBoolean p2, cn.metty.avalon.GbookNetWhitelist$Report p3, String p4, boolean p5)
    {
        cn.metty.avalon.GbookNetWhitelist.deliver(p2, p3, cn.metty.avalon.GbookNetWhitelist.result(p4, p5, "timeout", "8 \u79d2\u5185\u670d\u52a1\u7aef\u6ca1\u6709\u56de\u5e94"));
        return;
    }

    static synthetic void lambda$operate$1(String p3, boolean p4, java.util.concurrent.atomic.AtomicBoolean p5, cn.metty.avalon.GbookNetWhitelist$Report p6)
    {
        try {
            org.json.JSONObject v3_1 = cn.metty.avalon.GbookNetWhitelist.operateSync(p3, p4);
        } catch (cn.metty.avalon.GbookNetWhitelist$0 v0_4) {
            v3_1 = cn.metty.avalon.GbookNetWhitelist.result(v3_1, p4, "denied", String.valueOf(v0_4));
        } catch (cn.metty.avalon.GbookNetWhitelist$0 v0_2) {
            v3_1 = cn.metty.avalon.GbookNetWhitelist.result(v3_1, p4, "failed", new StringBuilder().append(v0_2.getClass().getSimpleName()).append(": ").append(v0_2.getMessage()).toString());
        } catch (cn.metty.avalon.GbookNetWhitelist$0 v0_2) {
        }
        cn.metty.avalon.GbookNetWhitelist.MAIN.post(new cn.metty.avalon.GbookNetWhitelist$0(p5, p6, v3_1));
        return;
    }

    static synthetic void lambda$operate$2(java.util.concurrent.atomic.AtomicBoolean p0, cn.metty.avalon.GbookNetWhitelist$Report p1, org.json.JSONObject p2)
    {
        cn.metty.avalon.GbookNetWhitelist.deliver(p0, p1, p2);
        return;
    }

    static void operate(String p5, boolean p6, cn.metty.avalon.GbookNetWhitelist$Report p7)
    {
        java.util.concurrent.atomic.AtomicBoolean v0_1 = new java.util.concurrent.atomic.AtomicBoolean(0);
        cn.metty.avalon.GbookNetWhitelist.MAIN.postDelayed(new cn.metty.avalon.GbookNetWhitelist$1(v0_1, p7, p5, p6), 8000);
        cn.metty.avalon.GbookNetWhitelist.IPC.execute(new cn.metty.avalon.GbookNetWhitelist$2(p5, p6, v0_1, p7));
        return;
    }

    static org.json.JSONObject operateSync(String p5, boolean p6)
    {
        if ((p5 != null) && (p5.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+"))) {
            int v0_7 = cn.metty.avalon.GbookNetWhitelist.service();
            if (v0_7 != 0) {
                android.os.Parcel v1_2 = android.os.Parcel.obtain();
                android.os.Parcel v2 = android.os.Parcel.obtain();
                try {
                    int v4_0;
                    v1_2.writeInterfaceToken("com.desaysv.gbook.IGbookManager");
                    v1_2.writeString(p5);
                } catch (org.json.JSONObject v5_2) {
                    v1_2.recycle();
                    v2.recycle();
                    throw v5_2;
                }
                if (!p6) {
                    v4_0 = 0;
                } else {
                    v4_0 = 1;
                }
                v1_2.writeInt(v4_0);
                if (v0_7.transact(18, v1_2, v2, 0)) {
                    v2.readException();
                    v1_2.recycle();
                    v2.recycle();
                    return cn.metty.avalon.GbookNetWhitelist.result(p5, p6, 0, 0);
                } else {
                    org.json.JSONObject v5_3 = cn.metty.avalon.GbookNetWhitelist.result(p5, p6, "unknown_transaction", "\u670d\u52a1\u4e0d\u8ba4\u4e8b\u52a1 18\uff08\u8fd9\u7248\u63a5\u53e3\u91cc\u6ca1\u6709\u8fd9\u4e2a\u65b9\u6cd5\uff09");
                    v1_2.recycle();
                    v2.recycle();
                    return v5_3;
                }
            } else {
                return cn.metty.avalon.GbookNetWhitelist.result(p5, p6, "no_service", "\u53d6\u4e0d\u5230 sv_gbook_service\uff08\u8fd9\u53f0\u8f66\u6ca1\u6709 DsvGbook\uff0c\u6216\u8005\u53d6\u670d\u52a1\u88ab\u62e6\uff09");
            }
        } else {
            return cn.metty.avalon.GbookNetWhitelist.result(p5, p6, "bad_package", "\u5305\u540d\u683c\u5f0f\u6709\u8bef");
        }
    }

    static org.json.JSONObject result(String p3, boolean p4, String p5, String p6)
    {
        org.json.JSONObject v0_1 = new org.json.JSONObject();
        try {
            v0_1.put("service", "sv_gbook_service");
        } catch (String v3) {
            return v0_1;
        }
        if (p3 == null) {
            p3 = "";
        }
        int v4_1;
        v0_1.put("pkg", p3);
        int v1_0 = 1;
        if (p4 == 0) {
            v4_1 = 0;
        } else {
            v4_1 = 1;
        }
        v0_1.put("enable", v4_1);
        if (p5 != null) {
            v1_0 = 0;
        } else {
        }
        v0_1.put("ok", v1_0);
        if (p5 != null) {
            v0_1.put("reason", p5);
        }
        if (p6 == null) {
            return v0_1;
        } else {
            v0_1.put("message", p6);
            return v0_1;
        }
    }

    private static android.os.IBinder service()
    {
        try {
            ReflectiveOperationException v0_5 = Class.forName("android.os.ServiceManager");
            Class[] v3 = new Class[1];
            v3[0] = String;
            ReflectiveOperationException v0_1 = v0_5.getMethod("getService", v3);
            IllegalStateException v1_0 = new Object[1];
            v1_0[0] = "sv_gbook_service";
            return ((android.os.IBinder) v0_1.invoke(0, v1_0));
        } catch (ReflectiveOperationException v0_4) {
            throw new IllegalStateException("ServiceManager.getService \u53cd\u5c04\u5931\u8d25", v0_4);
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/GuardianService;
// ============================================================
package cn.metty.avalon;
public final class GuardianService extends android.app.Service {
    private static final String CHANNEL = "avalon_guardian";
    private static final long REPLAY_MS = 900000;
    static final String SAVED = "whitelist.confirmedInstalls";
    private static volatile boolean running;
    private boolean busy;
    private boolean destroyed;
    private boolean dirty;
    private final android.content.BroadcastReceiver installs;
    private final android.os.Handler main;
    private android.content.SharedPreferences prefs;
    private boolean registered;
    private final Runnable replay;
    private boolean started;
    private final java.util.concurrent.ExecutorService worker;

    public static synthetic void $r8$lambda$42UH2sHan4wTAXCzQfEXMv8ONng(cn.metty.avalon.GuardianService p0)
    {
        p0.reconcile();
        return;
    }

    public GuardianService()
    {
        this.main = new android.os.Handler(android.os.Looper.getMainLooper());
        this.worker = java.util.concurrent.Executors.newSingleThreadExecutor();
        this.replay = new cn.metty.avalon.GuardianService$4(this);
        this.installs = new cn.metty.avalon.GuardianService$1(this);
        return;
    }

    static synthetic void access$000(cn.metty.avalon.GuardianService p0)
    {
        p0.reconcile();
        return;
    }

    private void applyReplay(java.util.Map p7)
    {
        if ((!this.destroyed) && (cn.metty.avalon.GuardianService.auto(this))) {
            java.util.HashSet v0_1 = new java.util.HashSet(this.prefs.getStringSet("whitelist.confirmedInstalls", java.util.Collections.emptySet()));
            boolean v2_3 = v0_1.retainAll(new java.util.HashSet(p7.values()));
            java.util.ArrayList v3_2 = new java.util.ArrayList(p7.keySet());
            if (v2_3) {
                this.prefs.edit().putStringSet("whitelist.confirmedInstalls", v0_1).apply();
            }
            if (!v3_2.isEmpty()) {
                cn.metty.avalon.WhitelistClient.addAutomatic(this, v3_2, new cn.metty.avalon.GuardianService$5(this, p7, v0_1));
                return;
            } else {
                this.finish(0);
                return;
            }
        } else {
            this.finish(0);
            return;
        }
    }

    static boolean auto(android.content.Context p2)
    {
        return p2.getSharedPreferences("avalon", 0).getBoolean("guardian", 1);
    }

    static int confirmedCount(android.content.Context p2)
    {
        return p2.getSharedPreferences("avalon", 0).getStringSet("whitelist.confirmedInstalls", java.util.Collections.emptySet()).size();
    }

    private void finish(boolean p4)
    {
        this.busy = 0;
        if ((!this.destroyed) && (cn.metty.avalon.GuardianService.auto(this))) {
            if (!this.dirty) {
                this.main.postDelayed(this.replay, 900000);
            } else {
                this.dirty = 0;
                this.reconcile();
            }
            return;
        } else {
            return;
        }
    }

    static boolean isRunning()
    {
        return cn.metty.avalon.GuardianService.running;
    }

    private void reconcile()
    {
        if ((!this.destroyed) && (cn.metty.avalon.GuardianService.auto(this))) {
            if (!this.busy) {
                this.busy = 1;
                this.main.removeCallbacks(this.replay);
                this.worker.execute(new cn.metty.avalon.GuardianService$3(this));
                return;
            } else {
                this.dirty = 1;
                return;
            }
        } else {
            return;
        }
    }

    static void sync(android.content.Context p3)
    {
        RuntimeException v3_1 = p3.getApplicationContext();
        android.content.Intent v0_1 = new android.content.Intent(v3_1, cn.metty.avalon.GuardianService);
        try {
            if (!cn.metty.avalon.GuardianService.auto(v3_1)) {
                v3_1.stopService(v0_1);
            } else {
                if (android.os.Build$VERSION.SDK_INT < 26) {
                    v3_1.startService(v0_1);
                } else {
                    v3_1.startForegroundService(v0_1);
                }
            }
        } catch (RuntimeException v3) {
        }
        return;
    }

    synthetic void lambda$applyReplay$0$cn-metty-avalon-GuardianService(java.util.Map p4, java.util.Set p5, org.json.JSONObject p6)
    {
        if (!this.destroyed) {
            String v0_3 = p6.optJSONArray("confirmed");
            int v1 = 0;
            while ((v0_3 != null) && (v1 < v0_3.length())) {
                String v2_2 = ((String) p4.get(v0_3.optString(v1)));
                if (v2_2 != null) {
                    p5.add(v2_2);
                }
                v1++;
            }
            if ((v0_3 != null) && (v0_3.length() > 0)) {
                this.prefs.edit().putStringSet("whitelist.confirmedInstalls", p5).apply();
            }
            this.finish(("ok".equals(p6.optString("state")) ^ 1));
            return;
        } else {
            return;
        }
    }

    synthetic void lambda$reconcile$0$cn-metty-avalon-GuardianService()
    {
        android.os.Handler v0_1 = new java.util.HashMap();
        try {
            android.os.Handler v1_5 = this.getPackageManager().getInstalledPackages(0).iterator();
        } catch (android.os.Handler v0) {
            this.main.post(new cn.metty.avalon.GuardianService$2(this));
            return;
        }
        while (v1_5.hasNext()) {
            String v2_4 = ((android.content.pm.PackageInfo) v1_5.next());
            if (v2_4.applicationInfo != null) {
                if ((this.getPackageName().equals(v2_4.packageName)) || ((v2_4.applicationInfo.flags & 129) == 0)) {
                    v0_1.put(v2_4.packageName, new StringBuilder().append(v2_4.packageName).append("@").append(v2_4.firstInstallTime).toString());
                } else {
                }
            } else {
            }
        }
        this.main.post(new cn.metty.avalon.GuardianService$0(this, v0_1));
        return;
    }

    synthetic void lambda$reconcile$1$cn-metty-avalon-GuardianService(java.util.Map p1)
    {
        this.applyReplay(p1);
        return;
    }

    synthetic void lambda$reconcile$2$cn-metty-avalon-GuardianService()
    {
        this.finish(1);
        return;
    }

    public android.os.IBinder onBind(android.content.Intent p1)
    {
        return 0;
    }

    public void onCreate()
    {
        android.content.IntentFilter v0_1;
        super.onCreate();
        this.prefs = this.getSharedPreferences("avalon", 0);
        if (android.os.Build$VERSION.SDK_INT < 26) {
            v0_1 = new android.app.Notification$Builder(this);
        } else {
            ((android.app.NotificationManager) this.getSystemService("notification")).createNotificationChannel(new android.app.NotificationChannel("avalon_guardian", "\u81ea\u52a8\u767d\u540d\u5355", 2));
            v0_1 = new android.app.Notification$Builder(this, "avalon_guardian");
        }
        int v3_4;
        android.app.Notification$Builder vtmp4 = v0_1.setContentTitle("Avalon \u7cbe\u7b80\u7248").setContentText("\u81ea\u52a8\u767d\u540d\u5355\u5df2\u5f00\u542f");
        if (this.getApplicationInfo().icon == 0) {
            v3_4 = 17301659;
        } else {
            v3_4 = this.getApplicationInfo().icon;
        }
        vtmp4.setSmallIcon(v3_4).setOngoing(1).setShowWhen(0);
        this.startForeground(1052, v0_1.build());
        android.content.IntentFilter v0_9 = new android.content.IntentFilter();
        v0_9.addAction("android.intent.action.PACKAGE_ADDED");
        v0_9.addAction("android.intent.action.PACKAGE_REMOVED");
        v0_9.addAction("android.intent.action.PACKAGE_REPLACED");
        v0_9.addDataScheme("package");
        this.registerReceiver(this.installs, v0_9);
        this.registered = 1;
        cn.metty.avalon.GuardianService.running = 1;
        return;
    }

    public void onDestroy()
    {
        this.destroyed = 1;
        cn.metty.avalon.GuardianService.running = 0;
        this.main.removeCallbacksAndMessages(0);
        if (this.registered) {
            this.unregisterReceiver(this.installs);
        }
        this.worker.shutdownNow();
        this.stopForeground(1);
        super.onDestroy();
        return;
    }

    public int onStartCommand(android.content.Intent p1, int p2, int p3)
    {
        if (cn.metty.avalon.GuardianService.auto(this)) {
            if (!this.started) {
                this.started = 1;
                this.reconcile();
            }
            return 1;
        } else {
            this.stopSelf();
            return 2;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/MainActivity;
// ============================================================
package cn.metty.avalon;
public class MainActivity extends android.app.Activity {
    static volatile boolean visible;
    private android.widget.TextView a11yState;
    private cn.metty.avalon.AppsNetScreen appsNet;
    private android.widget.TextView clockText;
    private android.widget.TextView dateText;
    private android.widget.TextView keyState;
    private android.widget.TextView lastState;
    final android.os.Handler main;
    private android.widget.TextView netState;
    private android.widget.TextView releasedState;
    private android.widget.FrameLayout rightHost;
    private cn.metty.avalon.StoreScreen store;
    private boolean subpage;
    private boolean ticking;
    private android.widget.TextView trafficBadge;
    cn.metty.avalon.UiKit ui;
    private cn.metty.avalon.WhitelistScreen whitelist;

    public static synthetic void $r8$lambda$LD4pLTBg5VqgqWW1Pw7o12KXJkU(cn.metty.avalon.MainActivity p0)
    {
        p0.showAppsNet();
        return;
    }

    public static synthetic void $r8$lambda$OnDgy9pWvFuVbwDle3tYR34YacU(cn.metty.avalon.MainActivity p0)
    {
        p0.openShafa();
        return;
    }

    public static synthetic void $r8$lambda$m0kxJJOp--45w-8SZzJ7TDaPJOU(cn.metty.avalon.MainActivity p0)
    {
        p0.showStore();
        return;
    }

    public static synthetic void $r8$lambda$sbOXufeMnaZ8gnECAbNaDKB38Oo(cn.metty.avalon.MainActivity p0)
    {
        p0.showWhitelist();
        return;
    }

    public static synthetic void $r8$lambda$sjREzvlzoy-smtuH8cItT8k0lNU(cn.metty.avalon.MainActivity p0)
    {
        p0.showMenu();
        return;
    }

    public MainActivity()
    {
        this.main = new android.os.Handler(android.os.Looper.getMainLooper());
        return;
    }

    static synthetic android.widget.TextView access$000(cn.metty.avalon.MainActivity p0)
    {
        return p0.clockText;
    }

    static synthetic android.widget.TextView access$100(cn.metty.avalon.MainActivity p0)
    {
        return p0.dateText;
    }

    static synthetic boolean access$202(cn.metty.avalon.MainActivity p0, boolean p1)
    {
        p0.ticking = p1;
        return p1;
    }

    static synthetic void access$300(cn.metty.avalon.MainActivity p0)
    {
        p0.refresh();
        return;
    }

    private void collapseCardBar()
    {
        try {
            RuntimeException v0_1 = this.getWindow().getDecorView();
            v0_1.setSystemUiVisibility((v0_1.getSystemUiVisibility() | 64));
        } catch (RuntimeException v0) {
        }
        return;
    }

    private boolean isOnline()
    {
        boolean v0_6 = ((android.net.ConnectivityManager) this.getSystemService("connectivity"));
        int v1 = 0;
        if (v0_6) {
            if (android.os.Build$VERSION.SDK_INT < 23) {
                boolean v0_1 = v0_6.getActiveNetworkInfo();
                if ((v0_1) && (v0_1.isConnected())) {
                    v1 = 1;
                }
                return v1;
            } else {
                int v2_0 = v0_6.getActiveNetwork();
                if (v2_0 != 0) {
                    boolean v0_4 = v0_6.getNetworkCapabilities(v2_0);
                    if ((v0_4) && (v0_4.hasCapability(12))) {
                        v1 = 1;
                    }
                    return v1;
                } else {
                    return 0;
                }
            }
        } else {
            return 0;
        }
    }

    static synthetic void lambda$menuCard$0(Runnable p0, android.view.View p1)
    {
        p0.run();
        return;
    }

    static synthetic void lambda$onCreate$0(android.content.Context p0)
    {
        cn.metty.avalon.SelfEnable.accessibility(p0);
        return;
    }

    static synthetic void lambda$switchRow$0(java.util.function.Consumer p0, android.widget.CompoundButton p1, boolean p2)
    {
        p0.accept(Boolean.valueOf(p2));
        return;
    }

    private android.view.View leftPane()
    {
        cn.metty.avalon.MainActivity v0 = this;
        android.widget.LinearLayout$LayoutParams v3_11 = this.ui.col();
        v3_11.setBackgroundColor(this.ui.bg);
        this.ui.pad(v3_11, 26, 16, 18, 16);
        android.widget.LinearLayout v6_0 = v3_11;
        android.widget.LinearLayout v1_15 = this.ui.row();
        android.widget.TextView v2_9 = new android.widget.ImageView(this);
        v2_9.setImageResource(2130771968);
        v2_9.setImportantForAccessibility(2);
        v1_15.addView(v2_9, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1109393408), this.ui.dp(1109393408)));
        this.ui.gap(v1_15, 12);
        android.widget.TextView v2_17 = this.ui.col();
        v2_17.addView(this.ui.bold(this.getString(2130837504), 1102053376, this.ui.ink));
        v2_17.addView(this.ui.text(this.versionName(), 1094713344, this.ui.muted));
        v1_15.addView(v2_17, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        v6_0.addView(v1_15, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v6_0, 14);
        int v12_1 = this.ui.card();
        this.ui.pad(v12_1, 18, 10, 18, 10);
        this.clockText = this.ui.bold("--:--", 1110441984, this.ui.ink);
        this.clockText.setIncludeFontPadding(0);
        v12_1.addView(this.clockText, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.dateText = this.ui.text("", 1096810496, this.ui.muted);
        v12_1.addView(this.dateText, new android.widget.LinearLayout$LayoutParams(-1, -2));
        v6_0.addView(v12_1, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v6_0, 12);
        android.widget.LinearLayout v1_7 = new android.widget.ScrollView(this);
        v1_7.setVerticalScrollBarEnabled(0);
        android.widget.TextView v2_3 = this.ui.col();
        v1_7.addView(v2_3, new android.widget.LinearLayout$LayoutParams(-1, -2));
        v6_0.addView(v1_7, new android.widget.LinearLayout$LayoutParams(-1, 0, 1065353216));
        android.widget.LinearLayout v1_9 = this.ui.row();
        this.keyState = this.statusTile(v1_9, "\u94a5\u5319");
        this.ui.gap(v1_9, 10);
        this.a11yState = this.statusTile(v1_9, "\u65e0\u969c\u788d");
        v2_3.addView(v1_9, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v2_3, 10);
        android.widget.LinearLayout v1_13 = this.ui.row();
        this.netState = this.statusTile(v1_13, "\u7f51\u7edc");
        this.ui.gap(v1_13, 10);
        this.releasedState = this.statusTile(v1_13, "\u5df2\u653e\u884c\u5e94\u7528");
        v2_3.addView(v1_13, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v2_3, 12);
        android.widget.LinearLayout v1_16 = v2_3;
        this.switchRow(v1_16, "\u60ac\u6d6e\u7403", "\u5355\u51fb=\u5168\u90e8\u5e94\u7528\uff0c\u957f\u6309=\u56db\u5411\u83dc\u5355", cn.metty.avalon.OverlayService.enabled(v0), new cn.metty.avalon.MainActivity$12(this)).setContentDescription("\u60ac\u6d6e\u7403");
        this.ui.space(v1_16, 10);
        this.switchRow(v1_16, "\u81ea\u52a8\u767d\u540d\u5355", "\u6bcf 15 \u5206\u949f\u91cd\u653e + \u65b0\u88c5\u5373\u5165", cn.metty.avalon.GuardianService.auto(v0), new cn.metty.avalon.MainActivity$13(this)).setContentDescription("\u81ea\u52a8\u767d\u540d\u5355");
        this.ui.space(v1_16, 14);
        this.lastState = v0.ui.text("\u5c1a\u672a\u6267\u884c", 1095761920, v0.ui.muted);
        v0.ui.pad(v0.lastState, 4, 0, 4, 0);
        v1_16.addView(this.lastState, new android.widget.LinearLayout$LayoutParams(-1, -2));
        return v6_0;
    }

    private void menuCard(android.widget.LinearLayout p8, int p9, String p10, String p11, Runnable p12)
    {
        android.widget.LinearLayout v2 = this.ui.col();
        v2.setBackground(this.ui.round(this.ui.panel, this.ui.line, 1098907648));
        v2.setClipToOutline(1);
        this.ui.press(v2);
        v2.setFocusable(1);
        v2.setOnClickListener(new cn.metty.avalon.MainActivity$4(p12));
        this.ui.pad(v2, 14, 14, 12, 14);
        android.widget.LinearLayout v12_2 = this.ui.row();
        int v0_7 = new android.widget.ImageView(this);
        v0_7.setImageResource(p9);
        v0_7.setScaleType(android.widget.ImageView$ScaleType.FIT_CENTER);
        v0_7.setImportantForAccessibility(2);
        v12_2.addView(v0_7, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1111490560), this.ui.dp(1111490560)));
        this.ui.gap(v12_2, 12);
        android.widget.LinearLayout$LayoutParams v9_7 = this.ui.col();
        v9_7.addView(this.ui.bold(p10, 1099956224, this.ui.ink), new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v9_7, 3);
        v9_7.addView(this.ui.text(p11, 1094713344, this.ui.muted), new android.widget.LinearLayout$LayoutParams(-1, -2));
        v12_2.addView(v9_7, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        v12_2.addView(this.ui.text("\u203a", 1102053376, this.ui.muted));
        v2.addView(v12_2, new android.widget.LinearLayout$LayoutParams(-1, -2));
        p8.addView(v2, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        return;
    }

    private void openFromIntent(android.content.Intent p2)
    {
        boolean v2_1;
        if (p2) {
            v2_1 = p2.getStringExtra("page");
        } else {
            v2_1 = 0;
        }
        if ("net".equals(v2_1)) {
            this.showAppsNet();
        }
        return;
    }

    private void openShafa()
    {
        String v0_3 = this.getPackageManager().getLaunchIntentForPackage("com.shafa.markethd");
        if (v0_3 != null) {
            v0_3.addFlags(268435456);
            try {
                this.startActivity(v0_3);
            } catch (String v0) {
                this.report("\u7cfb\u7edf\u62d2\u7edd\u6253\u5f00\u6c99\u53d1\u52a9\u624b");
            }
            return;
        } else {
            this.report("\u6ca1\u6709\u627e\u5230\u6c99\u53d1\u52a9\u624b\uff08\u7528\u5e94\u7528\u5546\u5e97\u88c5\uff09");
            return;
        }
    }

    private void refresh()
    {
        if (this.keyState != null) {
            String v2_8;
            String v0_2 = cn.metty.avalon.SelfEnable.secure(this);
            if (v0_2 == null) {
                v2_8 = "\u672a\u6388\u6743";
            } else {
                v2_8 = "\u5df2\u6388\u6743";
            }
            String v2_1;
            this.keyState.setText(v2_8);
            String v2_0 = this.ui;
            if (v0_2 == null) {
                v2_1 = v2_0.warn;
            } else {
                v2_1 = v2_0.ok;
            }
            android.widget.TextView v1_1;
            this.keyState.setTextColor(v2_1);
            if (cn.metty.avalon.AutoService.inst == null) {
                v1_1 = 0;
            } else {
                v1_1 = 1;
            }
            String v3;
            if (v1_1 == null) {
                v3 = "\u672a\u6302\u8f7d";
            } else {
                v3 = "\u5df2\u6302\u8f7d";
            }
            String v0_1;
            this.a11yState.setText(v3);
            if (v1_1 == null) {
                android.widget.TextView v1_2 = this.ui;
                if (v0_2 == null) {
                    v0_1 = v1_2.muted;
                } else {
                    v0_1 = v1_2.warn;
                }
            } else {
                v0_1 = this.ui.ok;
            }
            String v2_4;
            this.a11yState.setTextColor(v0_1);
            String v0_4 = this.isOnline();
            if (v0_4 == null) {
                v2_4 = "\u672a\u8054\u7f51";
            } else {
                v2_4 = "\u5df2\u8054\u7f51";
            }
            String v0_5;
            this.netState.setText(v2_4);
            String v2_5 = this.ui;
            if (v0_4 == null) {
                v0_5 = v2_5.warn;
            } else {
                v0_5 = v2_5.ok;
            }
            this.netState.setTextColor(v0_5);
            this.releasedState.setText(new StringBuilder().append(cn.metty.avalon.AppsNetScreen.allowedCount(this)).append(" \u4e2a").toString());
            this.releasedState.setTextColor(this.ui.ink);
            String v0_8 = cn.metty.avalon.AutoService.notice;
            if ((v0_8 == null) || (v0_8.isEmpty())) {
                v0_8 = "\u5c1a\u672a\u6267\u884c";
            }
            if (this.lastState != null) {
                this.lastState.setText(v0_8);
            }
            return;
        } else {
            return;
        }
    }

    private void showAppsNet()
    {
        this.subpage = 1;
        this.appsNet = new cn.metty.avalon.AppsNetScreen(this, this.ui, new cn.metty.avalon.MainActivity$3(this));
        this.rightHost.removeAllViews();
        this.rightHost.addView(this.appsNet.build(), new android.widget.FrameLayout$LayoutParams(-1, -1));
        return;
    }

    private void showMenu()
    {
        this.subpage = 0;
        this.appsNet = 0;
        this.whitelist = 0;
        this.store = 0;
        this.rightHost.removeAllViews();
        android.widget.LinearLayout v8 = this.ui.col();
        this.ui.pad(v8, 18, 16, 22, 16);
        v8.addView(this.ui.bold("\u529f\u80fd", 1102053376, this.ui.ink), new android.widget.LinearLayout$LayoutParams(-1, -2));
        v8.addView(this.ui.text("\u5e38\u7528\u8bbe\u7f6e\u4e0e\u5de5\u5177", 1094713344, this.ui.muted), new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v8, 12);
        android.widget.FrameLayout v1_8 = this.ui.row();
        void v0_1 = this.menuCard(v1_8, 2130771970, "\u5e94\u7528\u8054\u7f51\u8bbe\u7f6e", "\u957f\u6309\u5e94\u7528 \u2192 \u63d0\u4ea4\u8054\u7f51\u767d\u540d\u5355", new cn.metty.avalon.MainActivity$5(this));
        this.ui.gap(v1_8, 12);
        void v0_2 = v0_1.menuCard(v1_8, 2130771972, "\u5e94\u7528\u5546\u5e97", "\u5b89\u88c5 / \u66f4\u65b0\u52a9\u624b\u548c\u5e38\u7528\u5de5\u5177", new cn.metty.avalon.MainActivity$6(this));
        v8.addView(v1_8, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v8, 12);
        android.widget.FrameLayout v1_12 = this.ui.row();
        void v0_3 = v0_2.menuCard(v1_12, 2130771973, "\u5e94\u7528\u767d\u540d\u5355", "\u539f\u5382\u7ba1\u5bb6\u540d\u5355\uff1a\u522b\u6e05\u6211\u7684\u5e94\u7528", new cn.metty.avalon.MainActivity$7(this));
        this.ui.gap(v1_12, 12);
        void v0_4 = v0_3.menuCard(v1_12, 2130771971, "\u6c99\u53d1\u52a9\u624b", "com.shafa.markethd", new cn.metty.avalon.MainActivity$8(this));
        v8.addView(v1_12, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v8, 12);
        android.widget.FrameLayout v1_16 = this.ui.row();
        v0_4.menuCard(v1_16, 2130771969, "\u5de5\u7a0b\u6a21\u5f0f", "\u4ee5\u592a\u7f51\u68c0\u6d4b\u63a7\u5236\u53f0", new cn.metty.avalon.MainActivity$9(this));
        this.ui.gap(v1_16, 12);
        v1_16.addView(new android.view.View(this), new android.widget.LinearLayout$LayoutParams(0, 1, 1065353216));
        v8.addView(v1_16, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.rightHost.addView(v8, new android.widget.FrameLayout$LayoutParams(-1, -1));
        return;
    }

    private void showStore()
    {
        this.subpage = 1;
        this.appsNet = 0;
        this.store = new cn.metty.avalon.StoreScreen(this, this.ui, new cn.metty.avalon.MainActivity$3(this));
        this.rightHost.removeAllViews();
        this.rightHost.addView(this.store.build(), new android.widget.FrameLayout$LayoutParams(-1, -1));
        return;
    }

    private void showWhitelist()
    {
        this.subpage = 1;
        this.whitelist = new cn.metty.avalon.WhitelistScreen(this, this.ui, new cn.metty.avalon.MainActivity$3(this));
        this.rightHost.removeAllViews();
        this.rightHost.addView(this.whitelist.build(), new android.widget.FrameLayout$LayoutParams(-1, -1));
        return;
    }

    private void startClock()
    {
        this.main.post(new cn.metty.avalon.MainActivity$1(this));
        this.tick();
        return;
    }

    private void statusDivider(android.widget.LinearLayout p5)
    {
        android.view.View v0_1 = new android.view.View(this);
        v0_1.setBackgroundColor(this.ui.line);
        p5.addView(v0_1, new android.widget.LinearLayout$LayoutParams(-1, 1));
        return;
    }

    private android.widget.TextView statusRow(android.widget.LinearLayout p8, String p9)
    {
        android.widget.LinearLayout v2 = this.ui.row();
        this.ui.pad(v2, 0, 6, 0, 6);
        v2.addView(this.ui.text(p9, 1097859072, this.ui.muted), new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        android.widget.TextView v9_3 = this.ui.bold("\u2014", 1097859072, this.ui.ink);
        v9_3.setGravity(8388629);
        v2.addView(v9_3);
        p8.addView(v2, new android.widget.LinearLayout$LayoutParams(-1, -2));
        return v9_3;
    }

    private android.widget.TextView statusTile(android.widget.LinearLayout p9, String p10)
    {
        android.widget.LinearLayout v2 = this.ui.col();
        v2.setBackground(this.ui.round(this.ui.panelAlt, 0, 1096810496));
        this.ui.pad(v2, 14, 10, 14, 10);
        v2.addView(this.ui.text(p10, 1094713344, this.ui.muted), new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.ui.space(v2, 4);
        android.widget.TextView v10_4 = this.ui.bold("\u2014", 1099431936, this.ui.ink);
        v2.addView(v10_4, new android.widget.LinearLayout$LayoutParams(-1, -2));
        p9.addView(v2, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        return v10_4;
    }

    private android.widget.Switch switchRow(android.widget.LinearLayout p8, String p9, String p10, boolean p11, java.util.function.Consumer p12)
    {
        android.widget.LinearLayout v2 = this.ui.card();
        this.ui.pad(v2, 16, 12, 14, 12);
        android.widget.LinearLayout v0_1 = this.ui.row();
        v0_1.setGravity(16);
        android.widget.LinearLayout v1_2 = this.ui.col();
        v1_2.addView(this.ui.bold(p9, 1099956224, this.ui.ink));
        v1_2.addView(this.ui.text(p10, 1094713344, this.ui.muted));
        v0_1.addView(v1_2, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        android.widget.Switch v9_7 = new android.widget.Switch(this);
        v9_7.setChecked(p11);
        v9_7.setOnCheckedChangeListener(new cn.metty.avalon.MainActivity$0(p12));
        v0_1.addView(v9_7);
        v2.addView(v0_1, new android.widget.LinearLayout$LayoutParams(-1, -2));
        p8.addView(v2, new android.widget.LinearLayout$LayoutParams(-1, -2));
        return v9_7;
    }

    private void tick()
    {
        if (!this.ticking) {
            this.ticking = 1;
            this.main.post(new cn.metty.avalon.MainActivity$2(this));
            return;
        } else {
            return;
        }
    }

    private String versionName()
    {
        try {
            String v3_1;
            StringBuilder v1_3 = this.getPackageManager().getPackageInfo(this.getPackageName(), 0);
            StringBuilder v2_4 = new StringBuilder();
        } catch (StringBuilder v1) {
            return "";
        }
        if (v1_3.versionName != null) {
            v3_1 = v1_3.versionName;
        } else {
            v3_1 = "";
        }
        return v2_4.append(v3_1).append(" \u00b7 \u6784\u5efa ").append(v1_3.versionCode).toString();
    }

    synthetic void lambda$leftPane$0$cn-metty-avalon-MainActivity(Boolean p2)
    {
        cn.metty.avalon.OverlayService.setEnabled(this, p2.booleanValue());
        if (!p2.booleanValue()) {
            cn.metty.avalon.OverlayService.stop(this);
            this.report("\u60ac\u6d6e\u7403\u5df2\u5173\u95ed");
        } else {
            cn.metty.avalon.OverlayService.sync(this);
            this.report("\u60ac\u6d6e\u7403\u5df2\u5f00\u542f");
        }
        return;
    }

    synthetic void lambda$leftPane$1$cn-metty-avalon-MainActivity(Boolean p4)
    {
        String v4_2;
        this.getSharedPreferences("avalon", 0).edit().putBoolean("guardian", p4.booleanValue()).apply();
        cn.metty.avalon.GuardianService.sync(this);
        if (!p4.booleanValue()) {
            v4_2 = "\u81ea\u52a8\u767d\u540d\u5355\u5df2\u5173\u95ed";
        } else {
            v4_2 = "\u81ea\u52a8\u767d\u540d\u5355\u5df2\u5f00\u542f";
        }
        this.report(v4_2);
        return;
    }

    synthetic void lambda$report$0$cn-metty-avalon-MainActivity(String p1)
    {
        this.report(p1);
        return;
    }

    synthetic void lambda$showMenu$0$cn-metty-avalon-MainActivity()
    {
        cn.metty.avalon.AutoService.openEngMode(this);
        return;
    }

    public void onBackPressed()
    {
        if (!this.subpage) {
            super.onBackPressed();
            return;
        } else {
            this.showMenu();
            return;
        }
    }

    public void onCreate(android.os.Bundle p6)
    {
        super.onCreate(p6);
        this.ui = new cn.metty.avalon.UiKit(this);
        android.content.Intent v6_8 = this.ui.row();
        v6_8.setBackgroundColor(this.ui.bg);
        v6_8.setFocusableInTouchMode(1);
        v6_8.addView(this.leftPane(), new android.widget.LinearLayout$LayoutParams(0, -1, 1109917696));
        this.rightHost = new android.widget.FrameLayout(this);
        this.rightHost.setBackgroundColor(this.ui.bg);
        v6_8.addView(this.rightHost, new android.widget.LinearLayout$LayoutParams(0, -1, 1114112000));
        this.setContentView(v6_8);
        this.collapseCardBar();
        this.showMenu();
        cn.metty.avalon.OverlayService.sync(this);
        cn.metty.avalon.GuardianService.sync(this);
        if (cn.metty.avalon.SelfEnable.secure(this)) {
            new Thread(new cn.metty.avalon.MainActivity$10(this), "avalon-a11y").start();
        }
        this.startClock();
        this.openFromIntent(this.getIntent());
        return;
    }

    protected void onDestroy()
    {
        this.main.removeCallbacksAndMessages(0);
        super.onDestroy();
        return;
    }

    protected void onNewIntent(android.content.Intent p1)
    {
        super.onNewIntent(p1);
        this.setIntent(p1);
        this.openFromIntent(p1);
        this.refresh();
        return;
    }

    protected void onResume()
    {
        super.onResume();
        this.collapseCardBar();
        this.refresh();
        if (cn.metty.avalon.AutoService.running) {
            this.tick();
        }
        return;
    }

    protected void onStart()
    {
        super.onStart();
        cn.metty.avalon.MainActivity.visible = 1;
        cn.metty.avalon.OverlayService.sync(this);
        cn.metty.avalon.GuardianService.sync(this);
        return;
    }

    protected void onStop()
    {
        cn.metty.avalon.MainActivity.visible = 0;
        super.onStop();
        return;
    }

    void report(String p3)
    {
        if ((p3 != null) && (!p3.isEmpty())) {
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
                android.widget.Toast.makeText(this, p3, 0).show();
                if (this.lastState != null) {
                    this.lastState.setText(p3);
                }
                return;
            } else {
                this.main.post(new cn.metty.avalon.MainActivity$11(this, p3));
                return;
            }
        } else {
            return;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/OverlayService;
// ============================================================
package cn.metty.avalon;
public final class OverlayService extends android.app.Service {
    private static final String CHANNEL = "avalon_overlay";
    private static final int CLOSED = 0;
    private static final android.view.animation.DecelerateInterpolator EASE = None;
    private static final int GRID = 2;
    static final String PREF_ON = "orb.enabled";
    private static final int RING = 1;
    static final String SHAFA = "com.shafa.markethd";
    private static final String THEME = "desaysv_display_theme_color";
    private static volatile boolean windowAttached;
    private java.util.concurrent.Future appScan;
    private final java.util.ArrayList apps;
    private boolean catalogError;
    private boolean closing;
    private boolean dark;
    private boolean destroyed;
    private android.animation.ValueAnimator docking;
    private int iconSize;
    private boolean loaded;
    private final android.os.Handler main;
    private int margin;
    private int mode;
    private android.widget.TextView next;
    private cn.metty.avalon.OverlayService$Orb orb;
    private android.view.WindowManager$LayoutParams orbPosition;
    private final android.content.BroadcastReceiver packagesWatcher;
    private int page;
    private android.widget.TextView pageCount;
    private cn.metty.avalon.OverlayService$PageStrip pages;
    private android.content.SharedPreferences prefs;
    private android.widget.TextView previous;
    private android.view.View probe;
    private int revision;
    private final android.graphics.Rect safe;
    private android.widget.FrameLayout sheet;
    private android.widget.FrameLayout stage;
    private android.view.WindowManager$LayoutParams stageParams;
    private final android.database.ContentObserver themeWatcher;
    private boolean watchingPackages;
    private boolean watchingTheme;
    private android.view.WindowManager wm;
    private final java.util.concurrent.ExecutorService worker;

    public static synthetic void $r8$lambda$0CfFNi6NcO0p9v9xy_HztcVMkhI(cn.metty.avalon.OverlayService p0)
    {
        p0.sendBackKeepingRing();
        return;
    }

    static OverlayService()
    {
        cn.metty.avalon.OverlayService.EASE = new android.view.animation.DecelerateInterpolator();
        return;
    }

    public OverlayService()
    {
        this.main = new android.os.Handler(android.os.Looper.getMainLooper());
        this.worker = java.util.concurrent.Executors.newSingleThreadExecutor();
        this.safe = new android.graphics.Rect();
        this.apps = new java.util.ArrayList();
        this.themeWatcher = new cn.metty.avalon.OverlayService$1(this, this.main);
        this.packagesWatcher = new cn.metty.avalon.OverlayService$2(this);
        return;
    }

    private int accentSurface()
    {
        int v0_1;
        if (!this.dark) {
            v0_1 = -4005929;
        } else {
            v0_1 = -12819617;
        }
        return v0_1;
    }

    static synthetic boolean access$000(cn.metty.avalon.OverlayService p0)
    {
        return p0.readDark();
    }

    static synthetic boolean access$100(cn.metty.avalon.OverlayService p0)
    {
        return p0.dark;
    }

    static synthetic void access$1000(cn.metty.avalon.OverlayService p0)
    {
        p0.stopDocking();
        return;
    }

    static synthetic boolean access$102(cn.metty.avalon.OverlayService p0, boolean p1)
    {
        p0.dark = p1;
        return p1;
    }

    static synthetic android.view.WindowManager$LayoutParams access$1100(cn.metty.avalon.OverlayService p0)
    {
        return p0.orbPosition;
    }

    static synthetic int access$1200(cn.metty.avalon.OverlayService p0)
    {
        return p0.minX();
    }

    static synthetic int access$1300(cn.metty.avalon.OverlayService p0)
    {
        return p0.maxX();
    }

    static synthetic int access$1400(cn.metty.avalon.OverlayService p0)
    {
        return p0.minY();
    }

    static synthetic int access$1500(cn.metty.avalon.OverlayService p0)
    {
        return p0.maxY();
    }

    static synthetic void access$1600(cn.metty.avalon.OverlayService p0)
    {
        p0.moveBall();
        return;
    }

    static synthetic void access$1700(cn.metty.avalon.OverlayService p0)
    {
        p0.dock();
        return;
    }

    static synthetic void access$1800(cn.metty.avalon.OverlayService p0, boolean p1)
    {
        p0.close(p1);
        return;
    }

    static synthetic int access$1900(cn.metty.avalon.OverlayService p0)
    {
        return p0.ink();
    }

    static synthetic int access$200(cn.metty.avalon.OverlayService p0)
    {
        return p0.mode;
    }

    static synthetic int access$2000(cn.metty.avalon.OverlayService p0)
    {
        return p0.pageTotal();
    }

    static synthetic android.view.View access$2100(cn.metty.avalon.OverlayService p0, int p1, int p2)
    {
        return p0.appGrid(p1, p2);
    }

    static synthetic cn.metty.avalon.OverlayService$PageStrip access$2200(cn.metty.avalon.OverlayService p0)
    {
        return p0.pages;
    }

    static synthetic int access$2300(cn.metty.avalon.OverlayService p0, float p1)
    {
        return p0.dp(p1);
    }

    static synthetic void access$2400(cn.metty.avalon.OverlayService p0, int p1, boolean p2)
    {
        p0.selectPage(p1, p2);
        return;
    }

    static synthetic boolean access$300(cn.metty.avalon.OverlayService p0)
    {
        return p0.closing;
    }

    static synthetic void access$400(cn.metty.avalon.OverlayService p0, int p1, boolean p2)
    {
        p0.present(p1, p2);
        return;
    }

    static synthetic void access$500(cn.metty.avalon.OverlayService p0)
    {
        p0.loadApps();
        return;
    }

    static synthetic android.content.SharedPreferences access$600(cn.metty.avalon.OverlayService p0)
    {
        return p0.prefs;
    }

    static synthetic int access$700(int p0, int p1, int p2)
    {
        return cn.metty.avalon.OverlayService.clamp(p0, p1, p2);
    }

    static synthetic int access$800(cn.metty.avalon.OverlayService p0)
    {
        return p0.page;
    }

    static synthetic int access$802(cn.metty.avalon.OverlayService p0, int p1)
    {
        p0.page = p1;
        return p1;
    }

    static synthetic android.view.animation.DecelerateInterpolator access$900()
    {
        return cn.metty.avalon.OverlayService.EASE;
    }

    private android.view.View appGrid(int p17, int p18)
    {
        android.widget.LinearLayout v1_1 = new android.widget.LinearLayout(this);
        android.widget.TextView v2_1 = 1;
        v1_1.setOrientation(1);
        int v5 = (p17 * 16);
        int v6_6 = 4;
        int v3_6 = Math.max(1, Math.min(4, ((Math.max(0, Math.min(16, (this.apps.size() - v5))) + 3) / 4)));
        float v7_2 = ((float) Math.max(1, (p18 / v3_6)));
        int v8_3 = Math.max(1, Math.min(this.dp(1110179840), ((int) (1057971241 * v7_2))));
        int v9_3 = 0;
        while (v9_3 < v3_6) {
            android.widget.LinearLayout v10_1 = new android.widget.LinearLayout(this);
            int v12_1 = -1;
            v1_1.addView(v10_1, new android.widget.LinearLayout$LayoutParams(-1, 0, 1065353216));
            int v11_0 = 0;
            while (v11_0 < v6_6) {
                int v14_5 = (((v9_3 * 4) + v5) + v11_0);
                android.widget.LinearLayout v15_1 = new android.widget.LinearLayout(this);
                v15_1.setGravity(17);
                v15_1.setOrientation(v2_1);
                v10_1.addView(v15_1, new android.widget.LinearLayout$LayoutParams(0, v12_1, 1065353216));
                if (v14_5 < this.apps.size()) {
                    int v6_14 = ((cn.metty.avalon.OverlayService$App) this.apps.get(v14_5));
                    v15_1.setBackground(this.surface(0, this.dp(1094713344)));
                    v15_1.setContentDescription(v6_14.label);
                    v15_1.setFocusable(v2_1);
                    v15_1.setOnClickListener(new cn.metty.avalon.OverlayService$13(this, v6_14));
                    int v14_13 = new android.widget.ImageView(this);
                    v14_13.setScaleType(android.widget.ImageView$ScaleType.FIT_CENTER);
                    if (v6_14.icon == null) {
                        v14_13.setImageResource(17301651);
                    } else {
                        v14_13.setImageBitmap(v6_14.icon);
                    }
                    v15_1.addView(v14_13, v8_3, v8_3);
                    android.widget.TextView v2_0 = this.text(v6_14.label, Math.min(1096810496, ((v7_2 / this.density()) * 1049582633)), this.ink());
                    v2_0.setGravity(17);
                    v2_0.setSingleLine();
                    v2_0.setIncludeFontPadding(0);
                    v2_0.setPadding(this.dp(1073741824), this.dp(1065353216), this.dp(1073741824), 0);
                    v2_0.setEllipsize(android.text.TextUtils$TruncateAt.END);
                    v12_1 = -1;
                    v15_1.addView(v2_0, -1, -2);
                }
                v11_0++;
                v2_1 = 1;
                v6_6 = 4;
            }
            v9_3++;
            v2_1 = 1;
            v6_6 = 4;
        }
        return v1_1;
    }

    private android.content.Intent assistant()
    {
        return new android.content.Intent(this, cn.metty.avalon.MainActivity).setAction("android.intent.action.MAIN").addFlags(872415232);
    }

    private void buildGrid(int p28, int p29)
    {
        cn.metty.avalon.OverlayService$22 v2_48;
        android.widget.TextView v3_10 = this.dp(1092616192);
        String v5_8 = (v3_10 * 2);
        int v9_0 = Math.max(1, Math.min((this.safe.width() - v5_8), this.dp(1141800960)));
        int v4_31 = Math.max(1, ((Math.max(1, Math.min(16, (this.apps.size() - (this.page * 16)))) + 3) / 4));
        android.widget.FrameLayout v7_7 = this.dp(1116733440);
        android.widget.TextView v8_2 = this.dp(1111490560);
        if (this.pageTotal() <= 1) {
            v2_48 = this.dp(1092616192);
        } else {
            v2_48 = this.dp(1109393408);
        }
        int v10_6 = Math.max(1, Math.min((this.safe.height() - v5_8), Math.min(this.dp(1138982912), ((v8_2 + (v4_31 * v7_7)) + v2_48))));
        cn.metty.avalon.OverlayService$22 v2_55 = cn.metty.avalon.OverlayService.clamp((((this.iconSize / 2) + p28) + v3_10), v3_10, ((this.safe.width() - v9_0) - v3_10));
        if (p28 > (this.safe.width() / 2)) {
            v2_55 = cn.metty.avalon.OverlayService.clamp((((p28 - (this.iconSize / 2)) - v3_10) - v9_0), v3_10, ((this.safe.width() - v9_0) - v3_10));
        }
        int v11_1 = v2_55;
        int v12_0 = cn.metty.avalon.OverlayService.clamp((p29 - (v10_6 / 2)), v3_10, ((this.safe.height() - v10_6) - v3_10));
        this.sheet = new android.widget.FrameLayout(this);
        this.sheet.setBackground(this.surface(this.surfaceColor(), this.dp(1104150528)));
        this.sheet.setClickable(1);
        this.sheet.setElevation(((float) this.dp(1082130432)));
        this.sheet.setClipToOutline(1);
        cn.metty.avalon.OverlayService.put(this.stage, this.sheet, v9_0, v10_6, v11_1, v12_0);
        this.sheet.setPivotX(((float) cn.metty.avalon.OverlayService.clamp((p28 - v11_1), 0, v9_0)));
        this.sheet.setPivotY(((float) cn.metty.avalon.OverlayService.clamp((p29 - v12_0), 0, v10_6)));
        int v20 = Math.min(this.dp(1099431936), (v9_0 / 12));
        int v19_0 = Math.min(this.dp(1111490560), Math.max(this.dp(1108344832), (v10_6 / 4)));
        cn.metty.avalon.OverlayService$PageStrip v1_9 = this.text("\u6240\u6709\u5e94\u7528", 1101004800, this.ink());
        v1_9.setGravity(16);
        v1_9.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        int v18_0 = (v9_0 / 2);
        cn.metty.avalon.OverlayService.put(this.sheet, v1_9, v18_0, v19_0, v20, 0);
        cn.metty.avalon.OverlayService$PageStrip v1_10 = v18_0;
        int v12_1 = v19_0;
        cn.metty.avalon.OverlayService.put(this.sheet, this.button("\u5173\u95ed", "\u6536\u8d77\u5e94\u7528\u5217\u8868", new cn.metty.avalon.OverlayService$19(this)), this.dp(1113063424), Math.min(v12_1, this.dp(1110441984)), ((v9_0 - v20) - this.dp(1113063424)), Math.max(0, ((v12_1 - this.dp(1110441984)) / 2)));
        this.page = cn.metty.avalon.OverlayService.clamp(this.page, 0, (this.pageTotal() - 1));
        if (!this.apps.isEmpty()) {
            int v24_1;
            if (this.pageTotal() <= 1) {
                v24_1 = v20;
            } else {
                v24_1 = Math.min(this.dp(1109393408), (v10_6 / 7));
            }
            int v9_1 = (v9_0 - (v20 * 2));
            cn.metty.avalon.OverlayService$22 v2_31 = Math.max(1, ((v10_6 - v12_1) - v24_1));
            Math.max(1, (v2_31 / 4));
            this.pages = new cn.metty.avalon.OverlayService$PageStrip(this, v9_1, v2_31);
            cn.metty.avalon.OverlayService.put(this.sheet, this.pages, v9_1, v2_31, v20, v12_1);
            if (this.pageTotal() > 1) {
                int v23_1 = this.dp(1111490560);
                this.previous = this.button("\u2039", "\u4e0a\u4e00\u9875", new cn.metty.avalon.OverlayService$20(this));
                this.next = this.button("\u203a", "\u4e0b\u4e00\u9875", new cn.metty.avalon.OverlayService$21(this));
                this.pageCount = this.text("", 1096810496, this.secondary());
                this.pageCount.setGravity(17);
                int v26_1 = (v10_6 - v24_1);
                cn.metty.avalon.OverlayService.put(this.sheet, this.previous, v23_1, v24_1, (v1_10 - ((v23_1 * 3) / 2)), v26_1);
                int v4_26 = (v23_1 / 2);
                cn.metty.avalon.OverlayService.put(this.sheet, this.pageCount, v23_1, v24_1, (v1_10 - v4_26), v26_1);
                cn.metty.avalon.OverlayService.put(this.sheet, this.next, v23_1, v24_1, (v1_10 + v4_26), v26_1);
            }
            cn.metty.avalon.OverlayService$PageStrip v1_11 = this.pages;
            v1_11.post(new cn.metty.avalon.OverlayService$22(this, v1_11));
            return;
        } else {
            cn.metty.avalon.OverlayService$PageStrip v1_14;
            if (this.loaded) {
                if (!this.catalogError) {
                    v1_14 = "\u5c1a\u65e0\u53ef\u542f\u52a8\u7684\u7b2c\u4e09\u65b9\u5e94\u7528";
                } else {
                    v1_14 = "\u6682\u65f6\u65e0\u6cd5\u8bfb\u53d6\u5e94\u7528";
                }
            } else {
                v1_14 = "\u6b63\u5728\u8bfb\u53d6\u5e94\u7528\u2026";
            }
            android.widget.TextView v8_1 = this.text(v1_14, 1098907648, this.secondary());
            v8_1.setGravity(17);
            cn.metty.avalon.OverlayService.put(this.sheet, v8_1, v9_0, Math.max(1, (v10_6 - v12_1)), 0, v12_1);
            return;
        }
    }

    private void buildRing(int p16, int p17)
    {
        String v1_1 = this.safe.width();
        int v2_4 = this.safe.height();
        int v5_2 = Math.min(this.dp(1117519872), Math.max(this.dp(1112539136), (Math.min(v1_1, v2_4) / 4)));
        int v3_3 = Math.max(this.dp(1110966272), Math.min(this.dp(1123287040), Math.min(((v1_1 - v5_2) / 2), ((v2_4 - v5_2) / 2))));
        int v7 = (v3_3 * 2);
        int v10 = (v7 + v5_2);
        int v4_7 = (v10 / 2);
        String v1_4 = cn.metty.avalon.OverlayService.clamp(p16, v4_7, Math.max(v4_7, (v1_1 - v4_7)));
        int v2_3 = cn.metty.avalon.OverlayService.clamp(p17, v4_7, Math.max(v4_7, (v2_4 - v4_7)));
        this.sheet = new android.widget.FrameLayout(this);
        cn.metty.avalon.OverlayService.put(this.stage, this.sheet, v10, v10, (v1_4 - v4_7), (v2_3 - v4_7));
        int v2_6 = (((float) v10) / 1073741824);
        this.sheet.setPivotX(v2_6);
        this.sheet.setPivotY(v2_6);
        int v4_11 = v3_3;
        int v3_6 = v7;
        int v3_7 = v4_11;
        this.ringItem("\u6536\u8d77", 0, v3_3, v3_3, v5_2, new cn.metty.avalon.OverlayService$6(this)).ringItem("\u4e3b\u9875", 1, v3_3, 0, v5_2, new cn.metty.avalon.OverlayService$7(this)).ringItem("\u8054\u7f51\u8bbe\u7f6e", 4, v3_6, v4_11, v5_2, new cn.metty.avalon.OverlayService$8(this)).ringItem("\u8fd4\u56de", 2, v3_7, v3_6, v5_2, new cn.metty.avalon.OverlayService$9(this)).ringItem("\u6c99\u53d1\u52a9\u624b", 3, 0, v3_7, v5_2, new cn.metty.avalon.OverlayService$10(this));
        return;
    }

    private android.widget.TextView button(String p3, String p4, Runnable p5)
    {
        android.widget.TextView v3_1 = this.text(p3, 1098907648, this.ink());
        v3_1.setGravity(17);
        v3_1.setContentDescription(p4);
        v3_1.setBackground(this.surface(0, this.dp(1094713344)));
        v3_1.setFocusable(1);
        v3_1.setOnClickListener(new cn.metty.avalon.OverlayService$12(p5));
        return v3_1;
    }

    private static boolean canDraw(android.content.Context p2)
    {
        int v2_1;
        if (android.os.Build$VERSION.SDK_INT < 23) {
            if (p2.checkCallingOrSelfPermission("android.permission.SYSTEM_ALERT_WINDOW") != 0) {
                v2_1 = 0;
            } else {
                v2_1 = 1;
            }
        } else {
            v2_1 = android.provider.Settings.canDrawOverlays(p2);
        }
        return v2_1;
    }

    private static int clamp(int p0, int p1, int p2)
    {
        return Math.max(p1, Math.min(p0, Math.max(p1, p2)));
    }

    private void close(boolean p4)
    {
        cn.metty.avalon.OverlayService$Orb v0_0 = this.stage;
        int v1_0 = this.sheet;
        if (v0_0 != null) {
            if ((p4 == null) || (!this.closing)) {
                if (v1_0 != 0) {
                    v1_0.animate().cancel();
                }
                if ((p4 == null) || (v1_0 == 0)) {
                    this.sheet = 0;
                    this.stage = 0;
                    this.stageParams = 0;
                    this.pages = 0;
                    this.next = 0;
                    this.previous = 0;
                    this.pageCount = 0;
                    this.closing = 0;
                    this.mode = 0;
                    this.detach(v0_0);
                    if (this.orb != null) {
                        this.orb.setScaleX(1065353216);
                        this.orb.setScaleY(1065353216);
                        this.orb.setVisibility(0);
                    }
                    return;
                } else {
                    this.closing = 1;
                    v1_0.animate().alpha(0).scaleX(1064346583).scaleY(1064346583).setDuration(115).setInterpolator(cn.metty.avalon.OverlayService.EASE).withEndAction(new cn.metty.avalon.OverlayService$18(this, v0_0)).start();
                    return;
                }
            } else {
                return;
            }
        } else {
            return;
        }
    }

    private float density()
    {
        return this.getResources().getDisplayMetrics().density;
    }

    private void detach(android.view.View p2)
    {
        if ((p2 != null) && (p2.getParent() != null)) {
            try {
                this.wm.removeViewImmediate(p2);
            } catch (RuntimeException v2) {
            }
        }
        return;
    }

    private void dock()
    {
        android.animation.ValueAnimator v0_2;
        if ((this.orbPosition.x + (this.iconSize / 2)) <= this.safe.centerX()) {
            v0_2 = 0;
        } else {
            v0_2 = 1;
        }
        android.animation.ValueAnimator v0_4;
        this.prefs.edit().putBoolean("orb.right", v0_2).putFloat("orb.height", (((float) (this.orbPosition.y - this.minY())) / ((float) Math.max(1, (this.maxY() - this.minY()))))).apply();
        this.stopDocking();
        cn.metty.avalon.OverlayService$23 v1_9 = this.orbPosition.x;
        if (v0_2 == null) {
            v0_4 = this.minX();
        } else {
            v0_4 = this.maxX();
        }
        this.docking = android.animation.ValueAnimator.ofInt(new int[] {v1_9, v0_4}));
        this.docking.setDuration(160);
        this.docking.setInterpolator(cn.metty.avalon.OverlayService.EASE);
        this.docking.addUpdateListener(new cn.metty.avalon.OverlayService$23(this));
        this.docking.start();
        return;
    }

    private int dp(float p2)
    {
        return Math.round((p2 * this.density()));
    }

    static boolean enabled(android.content.Context p2)
    {
        return p2.getApplicationContext().getSharedPreferences("avalon", 0).getBoolean("orb.enabled", 1);
    }

    private void finishMeasure(android.view.View p11)
    {
        if ((this.probe == p11) && (!this.destroyed)) {
            cn.metty.avalon.OverlayService$Orb v0_5 = new int[2];
            p11.getLocationOnScreen(v0_5);
            android.view.WindowManager$LayoutParams v1_12 = new android.graphics.Rect();
            p11.getWindowVisibleDisplayFrame(v1_12);
            android.graphics.Rect v2_1 = new android.graphics.Rect(v0_5[0], v0_5[1], (v0_5[0] + p11.getWidth()), (v0_5[1] + p11.getHeight()));
            if (!v1_12.isEmpty()) {
                v2_1.intersect(v1_12);
            }
            android.view.WindowManager$LayoutParams v1_2 = new android.graphics.Point();
            this.wm.getDefaultDisplay().getRealSize(v1_2);
            if (android.os.Build$VERSION.SDK_INT >= 23) {
                int v4_5 = p11.getRootWindowInsets();
                if (v4_5 != 0) {
                    v2_1.intersect(v4_5.getStableInsetLeft(), v4_5.getStableInsetTop(), (v1_2.x - v4_5.getStableInsetRight()), (v1_2.y - v4_5.getStableInsetBottom()));
                }
            }
            if ((v1_2.x == 1920) && ((v1_2.y == 720) && (("msmnile_au".equals(android.os.Build.PRODUCT)) || (this.getPackageManager().hasSystemFeature("android.hardware.type.automotive"))))) {
                v2_1.intersect(120, 90, 1920, 720);
            }
            v2_1.offset((- v0_5[0]), (- v0_5[1]));
            this.safe.set(v2_1);
            this.detach(p11);
            this.probe = 0;
            if (cn.metty.avalon.OverlayService.canDraw(this)) {
                if (this.orb != null) {
                    this.restorePosition();
                    this.moveBall();
                    if (this.mode != 0) {
                        this.present(this.mode, 0);
                    }
                } else {
                    this.orb = new cn.metty.avalon.OverlayService$Orb(this);
                    this.orb.setSystemUiVisibility(64);
                    this.orbPosition = this.layout(this.iconSize, this.iconSize, 0);
                    this.restorePosition();
                    try {
                        this.wm.addView(this.orb, this.orbPosition);
                        cn.metty.avalon.OverlayService.windowAttached = 1;
                        this.loadApps();
                    } catch (RuntimeException v11) {
                        this.unavailable();
                    }
                }
                return;
            } else {
                this.stopSelf();
                return;
            }
        } else {
            return;
        }
    }

    private int ink()
    {
        int v0_1;
        if (!this.dark) {
            v0_1 = -14929353;
        } else {
            v0_1 = -919561;
        }
        return v0_1;
    }

    static synthetic void lambda$button$0(Runnable p0, android.view.View p1)
    {
        p0.run();
        return;
    }

    static synthetic int lambda$loadApps$1(java.text.Collator p2, cn.metty.avalon.OverlayService$App p3, cn.metty.avalon.OverlayService$App p4)
    {
        int v2_1 = p2.compare(p3.label, p4.label);
        if (v2_1 == 0) {
            v2_1 = p3.component.getPackageName().compareTo(p4.component.getPackageName());
        }
        return v2_1;
    }

    static synthetic void lambda$ringItem$0(Runnable p0, android.view.View p1)
    {
        p0.run();
        return;
    }

    private void launch(android.content.Intent p2)
    {
        if (!this.closing) {
            try {
                this.startActivity(p2);
                this.close(1);
            } catch (android.widget.Toast v2) {
                android.widget.Toast.makeText(this, "\u6b64\u5e94\u7528\u6682\u65f6\u65e0\u6cd5\u6253\u5f00", 0).show();
            }
            return;
        } else {
            return;
        }
    }

    private android.view.WindowManager$LayoutParams layout(int p8, int p9, boolean p10)
    {
        int v4;
        if (android.os.Build$VERSION.SDK_INT < 26) {
            v4 = 2002;
        } else {
            v4 = 2038;
        }
        int v5;
        if (p10 == 0) {
            v5 = 8;
        } else {
            v5 = 0;
        }
        android.view.WindowManager$LayoutParams v1_1 = new android.view.WindowManager$LayoutParams(p8, p9, v4, v5, -3);
        v1_1.gravity = 51;
        v1_1.softInputMode = 48;
        v1_1.systemUiVisibility = 64;
        return v1_1;
    }

    private void loadApps()
    {
        java.util.concurrent.Future v0_2 = (this.revision + 1);
        this.revision = v0_2;
        int v2_2 = Math.min(128, this.dp(1111490560));
        if (this.appScan != null) {
            this.appScan.cancel(1);
        }
        this.appScan = this.worker.submit(new cn.metty.avalon.OverlayService$5(this, v2_2, v0_2));
        return;
    }

    private int maxX()
    {
        return Math.max(this.minX(), ((this.safe.right - this.iconSize) - this.margin));
    }

    private int maxY()
    {
        return Math.max(this.minY(), ((this.safe.bottom - this.iconSize) - this.margin));
    }

    private void measureUsableArea()
    {
        this.detach(this.probe);
        RuntimeException v0_2 = new android.view.View(this);
        this.probe = v0_2;
        android.view.WindowManager$LayoutParams v1_1 = this.layout(-1, -1, 0);
        v1_1.alpha = 0;
        v1_1.flags = (v1_1.flags | 16);
        v0_2.addOnLayoutChangeListener(new cn.metty.avalon.OverlayService$14(this, v0_2));
        try {
            this.wm.addView(v0_2, v1_1);
        } catch (RuntimeException v0) {
            this.unavailable();
        }
        return;
    }

    private int minX()
    {
        return (this.safe.left + this.margin);
    }

    private int minY()
    {
        return (this.safe.top + this.margin);
    }

    private void moveBall()
    {
        if ((this.orb != null) && (this.orb.getParent() != null)) {
            try {
                this.wm.updateViewLayout(this.orb, this.orbPosition);
            } catch (RuntimeException v0) {
                this.unavailable();
            }
            return;
        } else {
            return;
        }
    }

    private void openPackage(String p2)
    {
        android.widget.Toast v2_2 = this.getPackageManager().getLaunchIntentForPackage(p2);
        if (v2_2 != null) {
            v2_2.addFlags(268435456);
            this.launch(v2_2);
            return;
        } else {
            android.widget.Toast.makeText(this, "\u6ca1\u6709\u627e\u5230\u6c99\u53d1\u52a9\u624b\uff08\u7528 install.sh \u88c5\uff09", 0).show();
            return;
        }
    }

    private int pageTotal()
    {
        return Math.max(1, ((this.apps.size() + 15) / 16));
    }

    private void present(int p6, boolean p7)
    {
        if ((!this.destroyed) && ((this.orb != null) && (!this.safe.isEmpty()))) {
            int v2_4;
            this.close(0);
            this.mode = p6;
            this.stage = new cn.metty.avalon.OverlayService$3(this, this);
            this.stage.setSystemUiVisibility(64);
            this.stage.setOnClickListener(new cn.metty.avalon.OverlayService$17(this));
            if (this.mode != 2) {
                v2_4 = 369494544;
            } else {
                if (!this.dark) {
                    v2_4 = 1412709696;
                } else {
                    v2_4 = 1745227800;
                }
            }
            this.stage.setBackgroundColor(v2_4);
            int v1_7 = this.layout(this.safe.width(), this.safe.height(), 0);
            v1_7.x = this.safe.left;
            v1_7.y = this.safe.top;
            try {
                this.wm.addView(this.stage, v1_7);
                this.stageParams = v1_7;
                long v0_6 = ((this.orbPosition.x - this.safe.left) + (this.iconSize / 2));
                int v1_15 = ((this.orbPosition.y - this.safe.top) + (this.iconSize / 2));
            } catch (android.view.ViewPropertyAnimator v6) {
                this.close(v0_6);
                this.unavailable();
                return;
            }
            if (p6 != 1) {
                this.buildGrid(v0_6, v1_15);
            } else {
                this.buildRing(v0_6, v1_15);
            }
            this.orb.setVisibility(4);
            if ((p7 != null) && (this.sheet != null)) {
                this.sheet.setAlpha(0);
                this.sheet.setScaleX(1064178811);
                this.sheet.setScaleY(1064178811);
                this.sheet.animate().alpha(1065353216).scaleX(1065353216).scaleY(1065353216).setDuration(180).setInterpolator(cn.metty.avalon.OverlayService.EASE).start();
            }
            return;
        } else {
            return;
        }
    }

    private static void put(android.widget.FrameLayout p2, android.view.View p3, int p4, int p5, int p6, int p7)
    {
        android.widget.FrameLayout$LayoutParams v0_1 = new android.widget.FrameLayout$LayoutParams(p4, p5, 51);
        v0_1.leftMargin = p6;
        v0_1.topMargin = p7;
        p2.addView(p3, v0_1);
        return;
    }

    private boolean readDark()
    {
        int v0 = 1;
        try {
            boolean v2_6 = android.provider.Settings$Global.getString(this.getContentResolver(), "desaysv_display_theme_color");
        } catch (boolean v2) {
            if ((this.getResources().getConfiguration().uiMode & 48) != 32) {
                v0 = 0;
            }
            return v0;
        }
        if (!"light".equalsIgnoreCase(v2_6)) {
            if ((!"dark".equalsIgnoreCase(v2_6)) && (!"night".equalsIgnoreCase(v2_6))) {
            } else {
                return 1;
            }
        } else {
            return 0;
        }
    }

    private void restorePosition()
    {
        int v0_1;
        android.view.WindowManager$LayoutParams v1_5 = this.orbPosition;
        if (!this.prefs.getBoolean("orb.right", 0)) {
            v0_1 = this.minX();
        } else {
            v0_1 = this.maxX();
        }
        v1_5.x = v0_1;
        this.orbPosition.y = (this.minY() + Math.round((Math.max(0, Math.min(1065353216, this.prefs.getFloat("orb.height", 1056964608))) * ((float) (this.maxY() - this.minY())))));
        return;
    }

    private void ringItem(String p7, int p8, int p9, int p10, int p11, Runnable p12)
    {
        float v3_0;
        android.widget.LinearLayout v8_2 = new android.widget.LinearLayout(this);
        v8_2.setOrientation(1);
        v8_2.setGravity(17);
        if (p8 != null) {
            v3_0 = this.surfaceColor();
        } else {
            v3_0 = this.accentSurface();
        }
        v8_2.setBackground(this.surface(v3_0, (p11 / 2)));
        v8_2.setElevation(((float) this.dp(1077936128)));
        v8_2.setContentDescription(p7);
        v8_2.setFocusable(1);
        v8_2.setOnClickListener(new cn.metty.avalon.OverlayService$16(p12));
        v8_2.addView(new cn.metty.avalon.OverlayService$Glyph(this, p8), Math.min((p11 / 3), this.dp(1102053376)), Math.min((p11 / 3), this.dp(1102053376)));
        android.widget.FrameLayout v7_1 = this.text(p7, Math.min(1096810496, ((((float) p11) / this.density()) / 1082130432)), this.ink());
        v7_1.setGravity(17);
        v7_1.setIncludeFontPadding(0);
        v8_2.addView(v7_1, -2, -2);
        cn.metty.avalon.OverlayService.put(this.sheet, v8_2, p11, p11, p9, p10);
        return;
    }

    private int secondary()
    {
        int v0_1;
        if (!this.dark) {
            v0_1 = -11310741;
        } else {
            v0_1 = -4930104;
        }
        return v0_1;
    }

    private void selectPage(int p6, boolean p7)
    {
        if ((this.pages != null) && (this.mode == 2)) {
            int v2 = 0;
            this.page = cn.metty.avalon.OverlayService.clamp(p6, 0, (this.pageTotal() - 1));
            this.pages.populate(this.page);
            android.widget.TextView v6_3 = this.pages;
            if (p7 == 0) {
                v6_3.scrollTo((this.page * this.pages.pageWidth), 0);
            } else {
                v6_3.smoothScrollTo((this.page * this.pages.pageWidth), 0);
            }
            if (this.pageCount != null) {
                int v7_12;
                this.pageCount.setText(new StringBuilder().append((this.page + 1)).append(" / ").append(this.pageTotal()).toString());
                if (this.page <= 0) {
                    v7_12 = 0;
                } else {
                    v7_12 = 1;
                }
                int v7_14;
                this.previous.setEnabled(v7_12);
                int v0_11 = 1065353216;
                if (this.page <= 0) {
                    v7_14 = 1050253722;
                } else {
                    v7_14 = 1065353216;
                }
                this.previous.setAlpha(v7_14);
                if ((this.page + 1) < this.pageTotal()) {
                    v2 = 1;
                }
                this.next.setEnabled(v2);
                if ((this.page + 1) >= this.pageTotal()) {
                    v0_11 = 1050253722;
                }
                this.next.setAlpha(v0_11);
            }
            return;
        } else {
            return;
        }
    }

    private void sendBackKeepingRing()
    {
        if ((this.stage != null) && (this.stageParams != null)) {
            try {
                android.os.Handler v0_3 = this.stageParams;
                v0_3.flags = (v0_3.flags | 8);
                this.wm.updateViewLayout(this.stage, this.stageParams);
            } catch (android.os.Handler v0) {
            }
            this.main.postDelayed(new cn.metty.avalon.OverlayService$11(this), 150);
            return;
        } else {
            return;
        }
    }

    static void setEnabled(android.content.Context p2, boolean p3)
    {
        p2.getApplicationContext().getSharedPreferences("avalon", 0).edit().putBoolean("orb.enabled", p3).apply();
        return;
    }

    static void stop(android.content.Context p2)
    {
        RuntimeException v2_1 = p2.getApplicationContext();
        try {
            v2_1.stopService(new android.content.Intent(v2_1, cn.metty.avalon.OverlayService));
        } catch (RuntimeException v2) {
        }
        return;
    }

    private void stopDocking()
    {
        if (this.docking != null) {
            this.docking.cancel();
            this.docking = 0;
        }
        return;
    }

    private android.graphics.drawable.Drawable surface(int p3, int p4)
    {
        android.graphics.drawable.GradientDrawable v0_1 = new android.graphics.drawable.GradientDrawable();
        v0_1.setColor(p3);
        v0_1.setCornerRadius(((float) p4));
        if (p3 != null) {
            android.content.res.ColorStateList v4_1;
            int vtmp1 = this.dp(1065353216);
            if (!this.dark) {
                v4_1 = -4207156;
            } else {
                v4_1 = -11376784;
            }
            v0_1.setStroke(vtmp1, v4_1);
        }
        android.content.res.ColorStateList v4_3;
        if (!this.dark) {
            v4_3 = 846374808;
        } else {
            v4_3 = 1115470508;
        }
        return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(v4_3), v0_1, 0);
    }

    private int surfaceColor()
    {
        int v0_1;
        if (!this.dark) {
            v0_1 = -135072269;
        } else {
            v0_1 = -249416642;
        }
        return v0_1;
    }

    public static void sync(android.content.Context p3)
    {
        RuntimeException v3_1 = p3.getApplicationContext();
        if (cn.metty.avalon.OverlayService.enabled(v3_1)) {
            String v0_3 = new android.content.Intent(v3_1, cn.metty.avalon.OverlayService);
            try {
                if (android.os.Build$VERSION.SDK_INT < 26) {
                    v3_1.startService(v0_3);
                } else {
                    v3_1.startForegroundService(v0_3);
                }
            } catch (RuntimeException v3_2) {
                android.util.Log.w("AvalonOverlay", "overlay service unavailable", v3_2);
            }
            return;
        } else {
            cn.metty.avalon.OverlayService.stop(v3_1);
            return;
        }
    }

    private android.widget.TextView text(String p2, float p3, int p4)
    {
        android.widget.TextView v0_1 = new android.widget.TextView(this);
        v0_1.setText(p2);
        v0_1.setTextSize(p3);
        v0_1.setTextColor(p4);
        return v0_1;
    }

    private void unavailable()
    {
        this.stopSelf();
        return;
    }

    synthetic void lambda$appGrid$0$cn-metty-avalon-OverlayService(cn.metty.avalon.OverlayService$App p1, android.view.View p2)
    {
        this.launch(android.content.Intent.makeMainActivity(p1.component).addFlags(268435456));
        return;
    }

    synthetic void lambda$buildGrid$0$cn-metty-avalon-OverlayService()
    {
        this.close(1);
        return;
    }

    synthetic void lambda$buildGrid$1$cn-metty-avalon-OverlayService()
    {
        this.selectPage((this.page - 1), 1);
        return;
    }

    synthetic void lambda$buildGrid$2$cn-metty-avalon-OverlayService()
    {
        this.selectPage((this.page + 1), 1);
        return;
    }

    synthetic void lambda$buildGrid$3$cn-metty-avalon-OverlayService(cn.metty.avalon.OverlayService$PageStrip p2)
    {
        if (this.pages == p2) {
            this.selectPage(this.page, 0);
        }
        return;
    }

    synthetic void lambda$buildRing$0$cn-metty-avalon-OverlayService()
    {
        this.close(1);
        return;
    }

    synthetic void lambda$buildRing$1$cn-metty-avalon-OverlayService()
    {
        this.launch(this.assistant());
        return;
    }

    synthetic void lambda$buildRing$2$cn-metty-avalon-OverlayService()
    {
        this.launch(this.assistant().putExtra("page", "net"));
        return;
    }

    synthetic void lambda$buildRing$3$cn-metty-avalon-OverlayService()
    {
        this.openPackage("com.shafa.markethd");
        return;
    }

    synthetic void lambda$close$0$cn-metty-avalon-OverlayService(android.widget.FrameLayout p2)
    {
        if (this.stage == p2) {
            this.close(0);
        }
        return;
    }

    synthetic void lambda$dock$0$cn-metty-avalon-OverlayService(android.animation.ValueAnimator p2)
    {
        this.orbPosition.x = ((Integer) p2.getAnimatedValue()).intValue();
        this.moveBall();
        return;
    }

    synthetic void lambda$loadApps$0$cn-metty-avalon-OverlayService(int p10, int p11)
    {
        java.util.ArrayList v0_1 = new java.util.ArrayList();
        cn.metty.avalon.OverlayService$0 v1_2 = this.getPackageManager();
        try {
            java.util.Iterator v2_0 = new android.content.Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
            java.util.HashSet v3_1 = new java.util.HashSet();
            int v4 = 0;
            java.util.Iterator v2_2 = v1_2.queryIntentActivities(v2_0, 0).iterator();
        } catch (java.text.Collator v10) {
            v4 = 1;
            this.main.post(new cn.metty.avalon.OverlayService$4(this, p11, v0_1, v4));
            return;
        }
        while (v2_2.hasNext()) {
            RuntimeException v5_2 = ((android.content.pm.ResolveInfo) v2_2.next());
            if (!Thread.currentThread().isInterrupted()) {
                if (v5_2.activityInfo != null) {
                    RuntimeException v5_4 = v5_2.activityInfo.applicationInfo;
                    if ((!this.getPackageName().equals(v5_4.packageName)) && ((v5_4.enabled) && ((v5_4.flags & 129) == 0))) {
                        if (v3_1.add(v5_4.packageName)) {
                            android.graphics.Canvas v6_11 = v1_2.getLaunchIntentForPackage(v5_4.packageName);
                            if (v6_11 != null) {
                                if (v6_11.getComponent() != null) {
                                    cn.metty.avalon.OverlayService$App v7_3 = new cn.metty.avalon.OverlayService$App(v6_11.getComponent(), String.valueOf(v5_4.loadLabel(v1_2)));
                                    try {
                                        RuntimeException v5_5 = v5_4.loadIcon(v1_2);
                                        v7_3.icon = android.graphics.Bitmap.createBitmap(p10, p10, android.graphics.Bitmap$Config.ARGB_8888);
                                        v5_5.setBounds(0, 0, p10, p10);
                                        v5_5.draw(new android.graphics.Canvas(v7_3.icon));
                                    } catch (RuntimeException v5) {
                                    }
                                    v0_1.add(v7_3);
                                } else {
                                }
                            }
                        } else {
                        }
                    }
                } else {
                }
            } else {
                return;
            }
        }
        java.util.Collections.sort(v0_1, new cn.metty.avalon.OverlayService$0(java.text.Collator.getInstance()));
        this.main.post(new cn.metty.avalon.OverlayService$4(this, p11, v0_1, v4));
        return;
    }

    synthetic void lambda$loadApps$2$cn-metty-avalon-OverlayService(int p2, java.util.List p3, boolean p4)
    {
        if ((!this.destroyed) && (this.revision == p2)) {
            this.apps.clear();
            this.apps.addAll(p3);
            this.loaded = 1;
            this.catalogError = p4;
            if ((this.mode == 2) && (!this.closing)) {
                this.present(2, 0);
            }
            return;
        } else {
            return;
        }
    }

    synthetic void lambda$measureUsableArea$0$cn-metty-avalon-OverlayService(android.view.View p1, android.view.View p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10)
    {
        if ((p1 == this.probe) && ((p5 > p3) && (p6 > p4))) {
            this.main.post(new cn.metty.avalon.OverlayService$15(this, p1));
        }
        return;
    }

    synthetic void lambda$measureUsableArea$1$cn-metty-avalon-OverlayService(android.view.View p1)
    {
        this.finishMeasure(p1);
        return;
    }

    synthetic void lambda$present$0$cn-metty-avalon-OverlayService(android.view.View p1)
    {
        this.close(1);
        return;
    }

    synthetic void lambda$sendBackKeepingRing$0$cn-metty-avalon-OverlayService()
    {
        if (!cn.metty.avalon.AutoService.back()) {
            android.widget.Toast.makeText(this, "\u65e0\u969c\u788d\u672a\u5f00\u542f\uff0c\u8fd4\u56de\u952e\u4e0d\u53ef\u7528\uff08\u6253\u5f00\u4e00\u6b21\u52a9\u624b\u4f1a\u81ea\u6108\uff09", 0).show();
        }
        return;
    }

    public android.os.IBinder onBind(android.content.Intent p1)
    {
        return 0;
    }

    public void onConfigurationChanged(android.content.res.Configuration p1)
    {
        super.onConfigurationChanged(p1);
        this.dark = this.readDark();
        this.stopDocking();
        if (this.orb != null) {
            this.measureUsableArea();
        }
        return;
    }

    public void onCreate()
    {
        android.content.IntentFilter v0_8;
        super.onCreate();
        this.prefs = this.getSharedPreferences("avalon", 0);
        this.wm = ((android.view.WindowManager) this.getSystemService("window"));
        this.iconSize = this.dp(1116995584);
        this.margin = this.dp(1092616192);
        this.dark = this.readDark();
        if (android.os.Build$VERSION.SDK_INT < 26) {
            v0_8 = new android.app.Notification$Builder(this);
        } else {
            ((android.app.NotificationManager) this.getSystemService("notification")).createNotificationChannel(new android.app.NotificationChannel("avalon_overlay", "\u52a9\u624b\u60ac\u6d6e\u7403", 2));
            v0_8 = new android.app.Notification$Builder(this, "avalon_overlay");
        }
        v0_8.setContentTitle("Avalon \u60ac\u6d6e\u7403").setContentText("\u8f7b\u70b9\u6253\u5f00\u5e94\u7528\uff0c\u957f\u6309\u6253\u5f00\u5feb\u6377\u83dc\u5355").setSmallIcon(this.getApplicationInfo().icon).setOngoing(1).setShowWhen(0).setContentIntent(android.app.PendingIntent.getActivity(this, 0, this.assistant(), 201326592));
        this.startForeground(1051, v0_8.build());
        try {
            this.getContentResolver().registerContentObserver(android.provider.Settings$Global.getUriFor("desaysv_display_theme_color"), 0, this.themeWatcher);
            this.watchingTheme = 1;
        } catch (android.content.IntentFilter v0) {
        }
        android.content.IntentFilter v0_18 = new android.content.IntentFilter();
        v0_18.addAction("android.intent.action.PACKAGE_ADDED");
        v0_18.addAction("android.intent.action.PACKAGE_REMOVED");
        v0_18.addAction("android.intent.action.PACKAGE_CHANGED");
        v0_18.addDataScheme("package");
        this.registerReceiver(this.packagesWatcher, v0_18);
        this.watchingPackages = 1;
        return;
    }

    public void onDestroy()
    {
        this.destroyed = 1;
        this.stopDocking();
        this.worker.shutdownNow();
        this.main.removeCallbacksAndMessages(0);
        if (this.watchingTheme) {
            this.getContentResolver().unregisterContentObserver(this.themeWatcher);
        }
        if (this.watchingPackages) {
            this.unregisterReceiver(this.packagesWatcher);
        }
        this.detach(this.probe);
        this.probe = 0;
        this.close(0);
        this.detach(this.orb);
        this.orb = 0;
        cn.metty.avalon.OverlayService.windowAttached = 0;
        this.stopForeground(1);
        super.onDestroy();
        return;
    }

    public int onStartCommand(android.content.Intent p1, int p2, int p3)
    {
        if (cn.metty.avalon.OverlayService.canDraw(this)) {
            if ((this.orb == null) && (this.probe == null)) {
                this.measureUsableArea();
            }
            return 1;
        } else {
            this.stopSelf();
            return 2;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/RebindReceiver;
// ============================================================
package cn.metty.avalon;
public final class RebindReceiver extends android.content.BroadcastReceiver {

    public RebindReceiver()
    {
        return;
    }

    public void onReceive(android.content.Context p2, android.content.Intent p3)
    {
        cn.metty.avalon.SelfEnable.writeBack(p2, new StringBuilder().append(p2.getPackageName()).append("/cn.metty.avalon.AutoService").toString());
        return;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/SelfEnable;
// ============================================================
package cn.metty.avalon;
final class SelfEnable {
    static final String COMP_SUFFIX = "/cn.metty.avalon.AutoService";
    static final String PERM = "android.permission.WRITE_SECURE_SETTINGS";

    private SelfEnable()
    {
        return;
    }

    static String accessibility(android.content.Context p5)
    {
        try {
            String v2_1 = new StringBuilder().append(p5.getPackageName()).append("/cn.metty.avalon.AutoService").toString();
            StringBuilder v3_1 = android.provider.Settings$Secure.getString(p5.getContentResolver(), "enabled_accessibility_services");
        } catch (String v5) {
            return 0;
        }
        if ((v3_1 == null) || (!v3_1.contains(v2_1))) {
            if ((v3_1 != null) && (!v3_1.isEmpty())) {
                if (!"null".equals(v3_1)) {
                    v2_1 = new StringBuilder().append(v3_1).append(":").append(v2_1).toString();
                } else {
                }
            }
            android.provider.Settings$Secure.putString(p5.getContentResolver(), "enabled_accessibility_services", v2_1);
        }
        if (android.provider.Settings$Secure.getInt(p5.getContentResolver(), "accessibility_enabled", 0) != 1) {
            android.provider.Settings$Secure.putInt(p5.getContentResolver(), "accessibility_enabled", 1);
        }
        return android.provider.Settings$Secure.getString(p5.getContentResolver(), "enabled_accessibility_services");
    }

    private static void cancelRebindAlarm(android.content.Context p1)
    {
        try {
            ((android.app.AlarmManager) p1.getSystemService("alarm")).cancel(cn.metty.avalon.SelfEnable.rebindAlarmIntent(p1));
        } catch (Throwable v1) {
        }
        return;
    }

    static synthetic void lambda$rebindAccessibility$0(android.content.Context p0, String p1)
    {
        cn.metty.avalon.SelfEnable.writeBack(p0, p1);
        return;
    }

    static void rebindAccessibility(android.content.Context p7, String p8)
    {
        try {
            cn.metty.avalon.SelfEnable$0 v1_6 = android.provider.Settings$Secure.getString(p7.getContentResolver(), "enabled_accessibility_services");
        } catch (long v7) {
            return;
        }
        if (v1_6 != null) {
            if (v1_6.contains(p8)) {
                cn.metty.avalon.SelfEnable.scheduleRebindAlarm(p7);
                String v2_1 = new StringBuilder();
                cn.metty.avalon.SelfEnable$0 v1_0 = v1_6.split(":");
                int v3_1 = v1_0.length;
                int v4 = 0;
                while (v4 < v3_1) {
                    String v5 = v1_0[v4];
                    if (!v5.isEmpty()) {
                        if (!v5.equals(p8)) {
                            if (v2_1.length() > 0) {
                                v2_1.append(58);
                            }
                            v2_1.append(v5);
                        } else {
                        }
                    }
                    v4++;
                }
                String v2_2;
                cn.metty.avalon.SelfEnable$0 v1_1 = p7.getContentResolver();
                if (v2_1.length() <= 0) {
                    v2_2 = "null";
                } else {
                    v2_2 = v2_1.toString();
                }
                android.provider.Settings$Secure.putString(v1_1, "enabled_accessibility_services", v2_2);
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new cn.metty.avalon.SelfEnable$0(p7, p8), 600);
                return;
            } else {
            }
        }
        return;
    }

    private static android.app.PendingIntent rebindAlarmIntent(android.content.Context p3)
    {
        return android.app.PendingIntent.getBroadcast(p3, 0, new android.content.Intent(p3, cn.metty.avalon.RebindReceiver), 134217728);
    }

    private static void scheduleRebindAlarm(android.content.Context p5)
    {
        try {
            ((android.app.AlarmManager) p5.getSystemService("alarm")).setExact(0, (System.currentTimeMillis() + 800), cn.metty.avalon.SelfEnable.rebindAlarmIntent(p5));
        } catch (Throwable v5) {
        }
        return;
    }

    static boolean secure(android.content.Context p3)
    {
        int v3_2;
        if (p3.checkPermission("android.permission.WRITE_SECURE_SETTINGS", android.os.Process.myPid(), android.os.Process.myUid()) != 0) {
            v3_2 = 0;
        } else {
            v3_2 = 1;
        }
        return v3_2;
    }

    static void writeBack(android.content.Context p4, String p5)
    {
        try {
            StringBuilder v2_4 = android.provider.Settings$Secure.getString(p4.getContentResolver(), "enabled_accessibility_services");
        } catch (Throwable v4) {
            return;
        }
        if ((v2_4 == null) || (!v2_4.contains(p5))) {
            if ((v2_4 != null) && (!v2_4.isEmpty())) {
                if (!"null".equals(v2_4)) {
                    p5 = new StringBuilder().append(v2_4).append(":").append(p5).toString();
                } else {
                }
            }
            android.provider.Settings$Secure.putString(p4.getContentResolver(), "enabled_accessibility_services", p5);
            if (android.provider.Settings$Secure.getInt(p4.getContentResolver(), "accessibility_enabled", 0) != 1) {
                android.provider.Settings$Secure.putInt(p4.getContentResolver(), "accessibility_enabled", 1);
            }
            cn.metty.avalon.SelfEnable.cancelRebindAlarm(p4);
            return;
        } else {
            cn.metty.avalon.SelfEnable.cancelRebindAlarm(p4);
            return;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/StartupReceiver;
// ============================================================
package cn.metty.avalon;
public final class StartupReceiver extends android.content.BroadcastReceiver {

    public StartupReceiver()
    {
        return;
    }

    public void onReceive(android.content.Context p2, android.content.Intent p3)
    {
        if ((p3) && ("android.intent.action.BOOT_COMPLETED".equals(p3.getAction()))) {
            cn.metty.avalon.OverlayService.sync(p2);
            cn.metty.avalon.GuardianService.sync(p2);
            return;
        } else {
            return;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/StoreScreen;
// ============================================================
package cn.metty.avalon;
final class StoreScreen {
    private static final String CATALOG = "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/store/catalog.json";
    private static final String CATALOG_HTTP = "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/store/catalog.json";
    private static final String DIR = "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/";
    private static final String DIR_HTTP = "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/";
    private final cn.metty.avalon.MainActivity a;
    private android.widget.LinearLayout list;
    private final Runnable onBack;
    private android.widget.TextView state;
    private final cn.metty.avalon.UiKit ui;

    StoreScreen(cn.metty.avalon.MainActivity p1, cn.metty.avalon.UiKit p2, Runnable p3)
    {
        this.a = p1;
        this.ui = p2;
        this.onBack = p3;
        return;
    }

    private void install(android.widget.TextView p12, android.widget.TextView p13, String p14, long p15, String p17, String p18, boolean p19)
    {
        p12.setEnabled(0);
        p12.setText("\u4e0b\u8f7d\u4e2d");
        p13.setText(new StringBuilder().append("\u4e0b\u8f7d ").append(p18).append("\u2026").toString());
        new Thread(new cn.metty.avalon.StoreScreen$9(this, p14, this.a.getApplicationContext(), p15, p17, p13, p12, p19), "avalon-store-install").start();
        return;
    }

    private int installedVersion(String p3)
    {
        try {
            return this.a.getPackageManager().getPackageInfo(p3, 0).versionCode;
        } catch (Exception v3) {
            return 0;
        }
    }

    static synthetic void lambda$install$1(android.widget.TextView p1, android.widget.TextView p2)
    {
        p1.setText("\u5df2\u4e0b\u8f7d\uff0c\u4ea4\u7ed9\u7cfb\u7edf\u5b89\u88c5\u2026");
        p2.setText("\u5b89\u88c5\u4e2d");
        return;
    }

    static synthetic void lambda$install$2(android.widget.TextView p1)
    {
        p1.setText("\u7cfb\u7edf\u5b89\u88c5\u754c\u9762\u5df2\u5f39\u51fa\uff0c\u70b9\u300c\u5b89\u88c5\u300d\u5373\u53ef");
        return;
    }

    static synthetic void lambda$install$3(android.widget.TextView p1, boolean p2, android.widget.TextView p3, Exception p4)
    {
        String v2_2;
        p1.setEnabled(1);
        if (p2 == null) {
            v2_2 = "\u5b89\u88c5";
        } else {
            v2_2 = "\u66f4\u65b0";
        }
        p1.setText(v2_2);
        p3.setText(new StringBuilder().append("\u5931\u8d25\uff1a").append(cn.metty.avalon.StoreScreen.message(p4)).toString());
        return;
    }

    private void load()
    {
        this.state.setText("\u6b63\u5728\u8bfb\u53d6\u6e05\u5355\u2026");
        this.list.removeAllViews();
        new Thread(new cn.metty.avalon.StoreScreen$3(this, this.a.getApplicationContext()), "avalon-store").start();
        return;
    }

    private static String message(Exception p3)
    {
        String v0_0 = p3.getMessage();
        if ((v0_0 == null) || (v0_0.isEmpty())) {
            v0_0 = p3.getClass().getSimpleName();
        }
        if (v0_0.length() > 60) {
            v0_0 = new StringBuilder().append(v0_0.substring(0, 60)).append("\u2026").toString();
        }
        return v0_0;
    }

    private void render(org.json.JSONArray p7)
    {
        this.state.setText(new StringBuilder().append("\u6765\u6e90\uff1a8155apk \u5b58\u50a8\u6876 \u00b7 \u5171 ").append(p7.length()).append(" \u9879").toString());
        this.list.removeAllViews();
        int v0_2 = 0;
        while (v0_2 < p7.length()) {
            android.view.View v1_5 = p7.optJSONObject(v0_2);
            if (v1_5 != null) {
                this.list.addView(this.row(v1_5), new android.widget.LinearLayout$LayoutParams(-1, -2));
            }
            v0_2++;
        }
        return;
    }

    private android.view.View row(org.json.JSONObject p28)
    {
        cn.metty.avalon.StoreScreen v1 = this;
        android.widget.TextView v2_7 = p28.optString("package");
        android.widget.TextView v3_4 = p28.optInt("versionCode", 0);
        long v5_0 = p28.optString("file");
        boolean v9_0 = p28.optLong("size", 0);
        String v11_0 = "";
        StringBuilder v6_9 = p28.optString("sha256", "");
        String v12_1 = p28.optString("name", v2_7);
        boolean v13_2 = this.a.getPackageName().equals(v2_7);
        android.widget.TextView v2_6 = this.installedVersion(v2_7);
        long v16_0 = this.ui.card();
        this.ui.pad(v16_0, 18, 12, 18, 12);
        android.widget.LinearLayout v14_1 = v16_0;
        long v15_6 = this.ui.row();
        String v7_18 = this.ui.col();
        String v19_1 = v5_0;
        v7_18.addView(this.ui.bold(v12_1, 1101004800, this.ui.ink));
        String v20_1 = v6_9;
        v7_18.addView(this.ui.text(new StringBuilder().append(p28.optString("versionName", "")).append(" \u00b7 \u6784\u5efa ").append(v3_4).toString(), 1095761920, this.ui.muted));
        cn.metty.avalon.StoreScreen$0 v0_4 = p28.optString("desc", "");
        if (!v0_4.isEmpty()) {
            v7_18.addView(this.ui.text(v0_4, 1095761920, this.ui.muted));
        }
        long v17_0;
        v15_6.addView(v7_18, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        this.ui.gap(v15_6, 10);
        cn.metty.avalon.StoreScreen$0 v0_1 = v1.ui.bold("\u5b89\u88c5", 1098907648, v1.ui.ink);
        v0_1.setGravity(17);
        this.ui.press(v0_1);
        v15_6.addView(v0_1, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1119879168), this.ui.dp(1110441984)));
        v14_1.addView(v15_6, new android.widget.LinearLayout$LayoutParams(-1, -2));
        android.widget.TextView v22 = this.ui.text("", 1095761920, this.ui.muted);
        this.ui.pad(v22, 0, 8, 0, 0);
        String v4_9 = v22;
        v14_1.addView(v4_9, new android.widget.LinearLayout$LayoutParams(-1, -2));
        long v21_1 = 1024;
        if (v2_6 > null) {
            if (v3_4 <= v2_6) {
                v17_0 = v9_0;
                v4_9.setText(new StringBuilder().append("\u5df2\u88c5 \u6784\u5efa ").append(v2_6).append(" \u00b7 \u5df2\u662f\u6700\u65b0").toString());
                v0_1.setText("\u5df2\u6700\u65b0");
                v0_1.setTextColor(this.ui.muted);
                v0_1.setBackground(this.ui.round(this.ui.panel, this.ui.line, 1094713344));
            } else {
                String v7_14 = new StringBuilder().append("\u5df2\u88c5 \u6784\u5efa ").append(v2_6).append(" \u2192 \u53ef\u66f4\u65b0\u5230 ").append(v3_4);
                if (v9_0 <= 0) {
                    v17_0 = v9_0;
                } else {
                    v17_0 = v9_0;
                    v11_0 = new StringBuilder().append(" \u00b7 ").append(((v9_0 / v21_1) / v21_1)).append(" MB").toString();
                }
                v4_9.setText(v7_14.append(v11_0).toString());
            }
        } else {
            StringBuilder v18_0;
            String v8_14 = new StringBuilder().append("\u672a\u5b89\u88c5");
            if (v9_0 <= 0) {
                v18_0 = v8_14;
            } else {
                v18_0 = v8_14;
                v11_0 = new StringBuilder().append(" \u00b7 ").append(((v9_0 / v21_1) / 1024)).append(" MB").toString();
            }
            v4_9.setText(v18_0.append(v11_0).toString());
            v17_0 = v9_0;
        }
        if (v3_4 > v2_6) {
            v0_1.setTextColor(this.ui.ink);
            v0_1.setBackground(this.ui.round(this.ui.accent, this.ui.line, 1094713344));
            android.widget.TextView v2_5 = v0_1;
            v2_5.setOnClickListener(new cn.metty.avalon.StoreScreen$0(this, v2_5, v4_9, v19_1, v17_0, v20_1, v12_1, v13_2));
        }
        return v14_1;
    }

    android.view.View build()
    {
        android.widget.LinearLayout v0_1 = this.ui.col();
        v0_1.setBackgroundColor(this.ui.bg);
        v0_1.setFocusableInTouchMode(1);
        android.widget.LinearLayout$LayoutParams v3_0 = this.ui.row();
        this.ui.pad(v3_0, 24, 12, 24, 6);
        android.widget.LinearLayout v1_9 = this.ui.bold("\u2039", 1105199104, this.ui.ink);
        v1_9.setGravity(17);
        v1_9.setContentDescription("\u8fd4\u56de");
        v1_9.setBackground(this.ui.round(this.ui.panelAlt, this.ui.line, 1094713344));
        this.ui.press(v1_9);
        v1_9.setOnClickListener(new cn.metty.avalon.StoreScreen$4(this));
        v3_0.addView(v1_9, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1111490560), this.ui.dp(1110441984)));
        this.ui.gap(v3_0, 14);
        v3_0.addView(this.ui.bold("\u5e94\u7528\u5546\u5e97", 1104150528, this.ui.ink));
        this.ui.gap(v3_0, 10);
        android.widget.LinearLayout v1_18 = this.ui.bold("\u5237\u65b0", 1097859072, this.ui.accent);
        v1_18.setGravity(17);
        v1_18.setBackground(this.ui.round(this.ui.accentSoft, this.ui.line, 1094713344));
        this.ui.press(v1_18);
        v1_18.setOnClickListener(new cn.metty.avalon.StoreScreen$5(this));
        v3_0.addView(v1_18, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1118830592), this.ui.dp(1110441984)));
        v0_1.addView(v3_0, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.state = this.ui.text("\u6765\u6e90\uff1a8155apk \u5b58\u50a8\u6876", 1095761920, this.ui.muted);
        this.ui.pad(this.state, 26, 2, 26, 4);
        v0_1.addView(this.state, new android.widget.LinearLayout$LayoutParams(-1, -2));
        android.widget.LinearLayout v6_3 = this.ui.scroller(v0_1);
        this.ui.pad(v6_3, 24, 4, 24, 18);
        this.list = this.ui.col();
        v6_3.addView(this.list, new android.widget.LinearLayout$LayoutParams(-1, -2));
        this.load();
        return v0_1;
    }

    synthetic void lambda$build$0$cn-metty-avalon-StoreScreen(android.view.View p1)
    {
        this.onBack.run();
        return;
    }

    synthetic void lambda$build$1$cn-metty-avalon-StoreScreen(android.view.View p1)
    {
        this.load();
        return;
    }

    synthetic void lambda$install$0$cn-metty-avalon-StoreScreen(String p7, android.content.Context p8, long p9, String p11, android.widget.TextView p12, android.widget.TextView p13, boolean p14)
    {
        try {
            cn.metty.avalon.MainActivity v0_1 = p7.substring((p7.lastIndexOf(47) + 1));
        } catch (cn.metty.avalon.MainActivity v0_2) {
            this.a.runOnUiThread(new cn.metty.avalon.StoreScreen$8(p13, p14, p12, v0_2));
            return;
        }
        if (v0_1.endsWith(".1")) {
            v0_1 = v0_1.substring(0, (v0_1.length() - 2));
        }
        cn.metty.avalon.MainActivity v7_2 = cn.metty.avalon.Updater.fetchApp(p8, p7, p9, p11, v0_1);
        this.a.runOnUiThread(new cn.metty.avalon.StoreScreen$6(p12, p13));
        cn.metty.avalon.Updater.installApk(p8, v7_2);
        this.a.runOnUiThread(new cn.metty.avalon.StoreScreen$7(p12));
        return;
    }

    synthetic void lambda$load$0$cn-metty-avalon-StoreScreen(android.content.Context p3)
    {
        try {
            IllegalStateException v3_6 = new org.json.JSONObject(cn.metty.avalon.Updater.fetchText(p3, "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/store/catalog.json", "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/store/catalog.json")).optJSONArray("apps");
        } catch (IllegalStateException v3_3) {
            this.a.runOnUiThread(new cn.metty.avalon.StoreScreen$2(this, v3_3));
            return;
        }
        if (v3_6 == null) {
            throw new IllegalStateException("\u6e05\u5355\u91cc\u6ca1\u6709 apps");
        } else {
            this.a.runOnUiThread(new cn.metty.avalon.StoreScreen$1(this, v3_6));
            return;
        }
    }

    synthetic void lambda$load$1$cn-metty-avalon-StoreScreen(org.json.JSONArray p1)
    {
        this.render(p1);
        return;
    }

    synthetic void lambda$load$2$cn-metty-avalon-StoreScreen(Exception p4)
    {
        this.state.setText(new StringBuilder().append("\u8bfb\u53d6\u5931\u8d25\uff1a").append(cn.metty.avalon.StoreScreen.message(p4)).toString());
        return;
    }

    synthetic void lambda$row$0$cn-metty-avalon-StoreScreen(android.widget.TextView p1, android.widget.TextView p2, String p3, long p4, String p6, String p7, boolean p8, android.view.View p9)
    {
        this.install(p1, p2, p3, p4, p6, p7, p8);
        return;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/UiKit;
// ============================================================
package cn.metty.avalon;
final class UiKit {
    final int accent;
    final int accentSoft;
    final int bg;
    final android.content.Context context;
    final int ink;
    final int line;
    final int muted;
    final boolean night;
    final int ok;
    final int panel;
    final int panelAlt;
    final float unit;
    final int warn;

    UiKit(android.content.Context p5)
    {
        int v0_23;
        this.context = p5;
        this.night = cn.metty.avalon.UiKit.isNight(p5);
        if (!this.night) {
            v0_23 = -1052691;
        } else {
            v0_23 = -15588565;
        }
        int v0_1;
        this.bg = v0_23;
        if (!this.night) {
            v0_1 = -328968;
        } else {
            v0_1 = -14929863;
        }
        int v0_3;
        this.panel = v0_1;
        if (!this.night) {
            v0_3 = -1840923;
        } else {
            v0_3 = -14468029;
        }
        int v0_5;
        this.panelAlt = v0_3;
        if (!this.night) {
            v0_5 = -15390164;
        } else {
            v0_5 = -1116685;
        }
        int v0_7;
        this.ink = v0_5;
        if (!this.night) {
            v0_7 = -11377562;
        } else {
            v0_7 = -5126969;
        }
        int v0_10;
        this.muted = v0_7;
        if (!this.night) {
            v0_10 = -3419186;
        } else {
            v0_10 = -13350061;
        }
        int v0_12;
        this.line = v0_10;
        if (!this.night) {
            v0_12 = -14655913;
        } else {
            v0_12 = -5644337;
        }
        int v0_14;
        this.accent = v0_12;
        if (!this.night) {
            v0_14 = -3152420;
        } else {
            v0_14 = -13544881;
        }
        int v0_16;
        this.accentSoft = v0_14;
        if (!this.night) {
            v0_16 = -8367854;
        } else {
            v0_16 = -1126245;
        }
        int v0_19;
        this.warn = v0_16;
        if (!this.night) {
            v0_19 = -13730481;
        } else {
            v0_19 = -6629456;
        }
        this.ok = v0_19;
        float v5_2 = p5.getResources().getDisplayMetrics();
        int v0_22 = ((float) Math.max(v5_2.widthPixels, v5_2.heightPixels));
        float v1_3 = ((float) Math.min(v5_2.widthPixels, v5_2.heightPixels));
        this.unit = Math.max(1059481190, Math.min(Math.max(v5_2.density, Math.min((v0_22 / 1152073728), (v1_3 / 1140981760))), Math.min((v0_22 / 1147535360), (v1_3 / 1136197632))));
        return;
    }

    static boolean isNight(android.content.Context p4)
    {
        int v0 = 1;
        try {
            boolean v2_3 = android.provider.Settings$Global.getString(p4.getContentResolver(), "desaysv_display_theme_color");
        } catch (boolean v2) {
            if ((p4.getResources().getConfiguration().uiMode & 48) != 32) {
                v0 = 0;
            }
            return v0;
        }
        if (!"light".equalsIgnoreCase(v2_3)) {
            if ((!"dark".equalsIgnoreCase(v2_3)) && (!"night".equalsIgnoreCase(v2_3))) {
            } else {
                return 1;
            }
        } else {
            return 0;
        }
    }

    android.widget.TextView bold(String p1, float p2, int p3)
    {
        android.widget.TextView v1_1 = this.text(p1, p2, p3);
        v1_1.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        return v1_1;
    }

    android.widget.LinearLayout card()
    {
        android.widget.LinearLayout v0 = this.col();
        v0.setBackground(this.round(this.panel, this.line, 1099956224));
        v0.setClipToOutline(1);
        return v0;
    }

    android.widget.LinearLayout col()
    {
        android.widget.LinearLayout v0_1 = new android.widget.LinearLayout(this.context);
        v0_1.setOrientation(1);
        return v0_1;
    }

    int dp(float p2)
    {
        return Math.round((p2 * this.unit));
    }

    void gap(android.widget.LinearLayout p4, int p5)
    {
        p4.addView(new android.view.View(this.context), new android.widget.LinearLayout$LayoutParams(this.dp(((float) p5)), 1));
        return;
    }

    void pad(android.view.View p1, int p2, int p3, int p4, int p5)
    {
        p1.setPadding(this.dp(((float) p2)), this.dp(((float) p3)), this.dp(((float) p4)), this.dp(((float) p5)));
        return;
    }

    void press(android.view.View p8)
    {
        p8.setFocusable(1);
        try {
            android.graphics.drawable.Drawable v5_0 = 812573897;
        } catch (RuntimeException v8) {
            return;
        }
        if (android.os.Build$VERSION.SDK_INT < 23) {
            if (!this.night) {
                v5_0 = 623143259;
            } else {
            }
            p8.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(v5_0), p8.getBackground(), this.round(-1, 0, 1094713344)));
            return;
        } else {
            if (!this.night) {
                v5_0 = 623143259;
            } else {
            }
            p8.setForeground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(v5_0), 0, this.round(-1, 0, 1094713344)));
            return;
        }
    }

    android.graphics.drawable.GradientDrawable round(int p2, int p3, float p4)
    {
        android.graphics.drawable.GradientDrawable v0_1 = new android.graphics.drawable.GradientDrawable();
        v0_1.setColor(p2);
        v0_1.setCornerRadius(((float) this.dp(p4)));
        if (p3 != 0) {
            v0_1.setStroke(Math.max(1, this.dp(1065353216)), p3);
        }
        return v0_1;
    }

    android.widget.LinearLayout row()
    {
        android.widget.LinearLayout v0_1 = new android.widget.LinearLayout(this.context);
        v0_1.setOrientation(0);
        v0_1.setGravity(16);
        return v0_1;
    }

    android.widget.LinearLayout scroller(android.view.ViewGroup p7)
    {
        android.widget.ScrollView v0_1 = new android.widget.ScrollView(this.context);
        v0_1.setId(16908298);
        v0_1.setFillViewport(0);
        v0_1.setVerticalScrollBarEnabled(0);
        android.widget.LinearLayout v2 = this.col();
        v0_1.addView(v2);
        p7.addView(v0_1, new android.widget.LinearLayout$LayoutParams(-1, 0, 1065353216));
        return v2;
    }

    void space(android.widget.LinearLayout p4, int p5)
    {
        p4.addView(new android.view.View(this.context), new android.widget.LinearLayout$LayoutParams(1, this.dp(((float) p5))));
        return;
    }

    android.graphics.drawable.Drawable surface(int p4, int p5, float p6)
    {
        android.content.res.ColorStateList v0_1;
        if (!this.night) {
            v0_1 = 623143259;
        } else {
            v0_1 = 812573897;
        }
        return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(v0_1), this.round(p4, p5, p6), this.round(-1, 0, p6));
    }

    android.widget.TextView text(String p3, float p4, int p5)
    {
        android.widget.TextView v0_1 = new android.widget.TextView(this.context);
        v0_1.setText(p3);
        v0_1.setTextColor(p5);
        v0_1.setIncludeFontPadding(0);
        v0_1.setTextSize(0, (p4 * this.unit));
        v0_1.setGravity(16);
        return v0_1;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/UpdateReceiver;
// ============================================================
package cn.metty.avalon;
public final class UpdateReceiver extends android.content.BroadcastReceiver {
    static final String ACTION = "cn.metty.avalon.UPDATE_RESULT";
    static final String EXTRA_APK = "cn.metty.avalon.APK";

    public UpdateReceiver()
    {
        return;
    }

    private static boolean openInstaller(android.content.Context p4, String p5)
    {
        StringBuilder v0_1 = new java.io.File(p5);
        if (v0_1.isFile()) {
            try {
                String v1_4 = new android.content.Intent("android.intent.action.VIEW");
                v1_4.setDataAndType(android.net.Uri.fromFile(v0_1), "application/vnd.android.package-archive");
                v1_4.addFlags(268435457);
                p4.startActivity(v1_4);
                cn.metty.avalon.Updater.log(p4, new StringBuilder().append("fallback ACTION_VIEW ").append(p5).toString());
                return 1;
            } catch (String v5_3) {
                cn.metty.avalon.Updater.log(1, new StringBuilder().append("fallback failed ").append(v5_3).toString());
                return 0;
            }
        } else {
            return 0;
        }
    }

    public void onReceive(android.content.Context p7, android.content.Intent p8)
    {
        if ((p8 != null) && ("cn.metty.avalon.UPDATE_RESULT".equals(p8.getAction()))) {
            String v3_0;
            String v0_1 = p8.getIntExtra("android.content.pm.extra.STATUS", 1);
            String v2_1 = p8.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
            switch (v0_1) {
                case -1:
                    v3_0 = "\u8bf7\u5728\u7cfb\u7edf\u5bf9\u8bdd\u6846\u91cc\u70b9\u300c\u5b89\u88c5\u300d";
                    break;
                case 0:
                    v3_0 = "\u5347\u7ea7\u5b8c\u6210\uff0c\u52a9\u624b\u5df2\u662f\u6700\u65b0\u7248\uff08\u91cd\u65b0\u6253\u5f00\u751f\u6548\uff09";
                    break;
                case 1:
                case 2:
                default:
                    StringBuilder v4_1;
                    String v3_3 = new StringBuilder().append("\u5b89\u88c5\u5931\u8d25\uff1a");
                    if (v2_1 != null) {
                        v4_1 = v2_1;
                    } else {
                        v4_1 = new StringBuilder().append("status=").append(v0_1).toString();
                    }
                    v3_0 = v3_3.append(v4_1).toString();
                    break;
                case 3:
                    v3_0 = "\u5df2\u53d6\u6d88\u5b89\u88c5";
                    break;
            }
            cn.metty.avalon.Updater.log(p7, new StringBuilder().append("session status=").append(v0_1).append(" msg=").append(v2_1).toString());
            if ((v0_1 != null) && (v0_1 != -1)) {
                StringBuilder v8_1 = p8.getStringExtra("cn.metty.avalon.APK");
                if ((v8_1 != null) && (cn.metty.avalon.UpdateReceiver.openInstaller(p7, v8_1))) {
                    v3_0 = new StringBuilder().append("\u4f1a\u8bdd\u5b89\u88c5\u5931\u8d25\uff08status=").append(v0_1).append("\uff09\uff0c\u5df2\u6539\u7528\u7cfb\u7edf\u5b89\u88c5\u754c\u9762").toString();
                }
            }
            android.widget.Toast.makeText(p7, v3_0, 1).show();
            return;
        } else {
            return;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/Updater;
// ============================================================
package cn.metty.avalon;
final class Updater {
    static final String DIR = "/sdcard/c2";
    private static final android.os.Handler MAIN = None;
    static final String MANIFEST = "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json";
    static final String MANIFEST_HTTP = "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json";
    private static volatile boolean busy;

    static Updater()
    {
        cn.metty.avalon.Updater.MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
        return;
    }

    private Updater()
    {
        return;
    }

    private static java.io.File download(android.content.Context p7, org.json.JSONObject p8)
    {
        String v0_3 = p8.optString("file", "");
        if (v0_3.isEmpty()) {
            throw new IllegalStateException("\u6e05\u5355\u7f3a file");
        } else {
            StringBuilder v3_2 = v0_3.substring((v0_3.lastIndexOf(47) + 1));
            if (v3_2.endsWith(".1")) {
                v3_2 = v3_2.substring(0, (v3_2.length() - 2));
            }
            long v4_5 = "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".substring(0, ("https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".lastIndexOf(47) + 1));
            long v2_3 = "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".substring(0, ("http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".lastIndexOf(47) + 1));
            java.io.File v5_2 = new java.io.File("/sdcard/c2");
            if ((!v5_2.isDirectory()) && ((!v5_2.mkdirs()) && (!v5_2.isDirectory()))) {
                throw new IllegalStateException("\u5efa\u4e0d\u4e86\u76ee\u5f55 /sdcard/c2");
            } else {
                boolean v6_8 = new java.io.File(v5_2, v3_2);
                try {
                    cn.metty.avalon.Updater.save(cn.metty.avalon.Updater.open(p7, new StringBuilder().append(v4_5).append(v0_3).toString()), v6_8);
                } catch (StringBuilder v3) {
                    cn.metty.avalon.Updater.save(cn.metty.avalon.Updater.open(p7, new StringBuilder().append(v2_3).append(v0_3).toString()), v6_8);
                }
                long v4_6 = p8.optLong("size", 0);
                if ((v4_6 > 0) && (v6_8.length() != v4_6)) {
                    throw new IllegalStateException(new StringBuilder().append("\u5927\u5c0f\u4e0d\u7b26\uff08").append(v6_8.length()).append(" \u2260 ").append(v4_6).append("\uff09").toString());
                } else {
                    IllegalStateException v7_3 = p8.optString("sha256", "");
                    if ((!v7_3.isEmpty()) && (!v7_3.equalsIgnoreCase(cn.metty.avalon.Updater.sha256(v6_8)))) {
                        throw new IllegalStateException("sha256 \u6821\u9a8c\u5931\u8d25");
                    } else {
                        return v6_8;
                    }
                }
            }
        }
    }

    private static org.json.JSONObject fetch(android.content.Context p2)
    {
        IllegalStateException v2_1 = new org.json.JSONObject(cn.metty.avalon.Updater.get(p2, "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json", "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json")).optJSONObject(cn.metty.avalon.Updater.keyFor(p2.getPackageName()));
        if (v2_1 == null) {
            throw new IllegalStateException("\u6e05\u5355\u91cc\u6ca1\u6709\u8fd9\u4e2a\u5305\u540d\u7684\u6761\u76ee");
        } else {
            return v2_1;
        }
    }

    static java.io.File fetchApp(android.content.Context p5, String p6, long p7, String p9, String p10)
    {
        java.io.File v2_2;
        String v0_1 = "https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".substring(0, ("https://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".lastIndexOf(47) + 1));
        String v1_3 = "http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".substring(0, ("http://8155apk-1258228274.cos.ap-beijing.myqcloud.com/avalonLite/version.json".lastIndexOf(47) + 1));
        if ((p9 == null) || (p9.isEmpty())) {
            v2_2 = new java.io.File("/sdcard/c2");
        } else {
            v2_2 = cn.metty.avalon.ApkProvider.directory(p5);
        }
        if ((!v2_2.isDirectory()) && ((!v2_2.mkdirs()) && (!v2_2.isDirectory()))) {
            throw new IllegalStateException(new StringBuilder().append("\u5efa\u4e0d\u4e86\u76ee\u5f55 ").append(v2_2.getAbsolutePath()).toString());
        } else {
            if ((p9 != null) && (!p9.isEmpty())) {
                p10 = new StringBuilder().append(p9).append(".apk").toString();
            }
            boolean v3_6 = new java.io.File(v2_2, p10);
            try {
                cn.metty.avalon.Updater.save(cn.metty.avalon.Updater.open(p5, new StringBuilder().append(v0_1).append(p6).toString()), v3_6);
            } catch (long v10) {
                cn.metty.avalon.Updater.save(cn.metty.avalon.Updater.open(p5, new StringBuilder().append(v1_3).append(p6).toString()), v3_6);
            }
            if ((p7 > 0) && (v3_6.length() != p7)) {
                throw new IllegalStateException(new StringBuilder().append("\u5927\u5c0f\u4e0d\u7b26\uff08").append(v3_6.length()).append(" \u2260 ").append(p7).append("\uff09").toString());
            } else {
                if ((p9 != null) && ((!p9.isEmpty()) && (!p9.equalsIgnoreCase(cn.metty.avalon.Updater.sha256(v3_6))))) {
                    throw new IllegalStateException("sha256 \u6821\u9a8c\u5931\u8d25");
                } else {
                    return v3_6;
                }
            }
        }
    }

    static String fetchText(android.content.Context p0, String p1, String p2)
    {
        return cn.metty.avalon.Updater.get(p0, p1, p2);
    }

    private static String get(android.content.Context p0, String p1, String p2)
    {
        try {
            String v0_1 = cn.metty.avalon.Updater.read(cn.metty.avalon.Updater.open(p0, p1));
            return v0_1;
        } catch (Exception v1) {
            return cn.metty.avalon.Updater.read(cn.metty.avalon.Updater.open(v0_1, p2));
        }
    }

    private static void install(android.content.Context p3, java.io.File p4)
    {
        String v0_0 = cn.metty.avalon.ApkProvider.uri(p3, p4);
        String v1_0 = new android.content.Intent("android.intent.action.VIEW").setDataAndType(v0_0, "application/vnd.android.package-archive").addFlags(268435457);
        v1_0.setClipData(android.content.ClipData.newRawUri("Avalon \u5b89\u88c5\u5305", v0_0));
        try {
            p3.getApplicationContext().startActivity(v1_0);
            cn.metty.avalon.Updater.log(p3, new StringBuilder().append("ACTION_VIEW ok ").append(p4.getName()).toString());
            return;
        } catch (RuntimeException v4_4) {
            cn.metty.avalon.Updater.log(p3, new StringBuilder().append("ACTION_VIEW failed ").append(v4_4).toString());
            throw v4_4;
        }
    }

    static void installApk(android.content.Context p0, java.io.File p1)
    {
        cn.metty.avalon.Updater.install(p0, p1);
        return;
    }

    static String keyFor(String p1)
    {
        String v1_2;
        if (!"com.ftms.car23mm".equals(p1)) {
            v1_2 = "avalon";
        } else {
            v1_2 = "camry";
        }
        return v1_2;
    }

    static synthetic void lambda$run$0(android.widget.TextView p7, android.content.Context p8)
    {
        try {
            cn.metty.avalon.Updater.say(p7, "\u68c0\u67e5\u4e2d\u2026");
            java.io.File v1_1 = cn.metty.avalon.Updater.fetch(p8);
            String v2_6 = v1_1.optInt("versionCode", 0);
            String v3_3 = cn.metty.avalon.Updater.ownVersion(p8);
        } catch (String v8_8) {
            cn.metty.avalon.Updater.say(p7, new StringBuilder().append("\u5931\u8d25\uff1a").append(cn.metty.avalon.Updater.shortMessage(v8_8)).toString());
            cn.metty.avalon.Updater.busy = 0;
            return;
        } catch (Throwable v7_1) {
            cn.metty.avalon.Updater.busy = 0;
            throw v7_1;
        }
        if (v2_6 > null) {
            if (v2_6 > v3_3) {
                cn.metty.avalon.Updater.say(p7, new StringBuilder().append("\u53d1\u73b0\u65b0\u7248\u672c ").append(v1_1.optString("versionName", "")).append("\uff08").append(v3_3).append(" \u2192 ").append(v2_6).append("\uff09\uff0c\u4e0b\u8f7d\u4e2d\u2026").toString());
                java.io.File v1_2 = cn.metty.avalon.Updater.download(p8, v1_1);
                cn.metty.avalon.Updater.say(p7, "\u4e0b\u8f7d\u5b8c\u6210\uff0c\u4ea4\u7ed9\u7cfb\u7edf\u5b89\u88c5\u2026");
                cn.metty.avalon.Updater.install(p8, v1_2);
                cn.metty.avalon.Updater.say(p7, "\u5df2\u4ea4\u7ed9\u7cfb\u7edf\u5b89\u88c5\u5668\uff0c\u6309\u63d0\u793a\u70b9\u300c\u5b89\u88c5\u300d");
                cn.metty.avalon.Updater.busy = 0;
                return;
            } else {
                cn.metty.avalon.Updater.say(p7, new StringBuilder().append("\u5df2\u662f\u6700\u65b0\uff08\u6784\u5efa ").append(v3_3).append("\uff09").toString());
                cn.metty.avalon.Updater.busy = 0;
                return;
            }
        } else {
            cn.metty.avalon.Updater.say(p7, "\u6e05\u5355\u683c\u5f0f\u4e0d\u5bf9\uff08\u7f3a versionCode\uff09");
            cn.metty.avalon.Updater.busy = 0;
            return;
        }
    }

    static synthetic void lambda$say$0(android.widget.TextView p0, String p1)
    {
        p0.setText(p1);
        return;
    }

    static void log(android.content.Context p4, String p5)
    {
        try {
            String v4_4 = new java.io.File("/sdcard/c2");
        } catch (String v4) {
            return;
        }
        if (!v4_4.isDirectory()) {
            v4_4.mkdirs();
        }
        java.io.FileWriter v0_1 = new java.io.FileWriter(new java.io.File(v4_4, "update.log"), 1);
        v0_1.write(new StringBuilder().append(new java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US).format(new java.util.Date())).append("  ").append(p5).append("\n").toString());
        v0_1.close();
        return;
    }

    private static java.net.HttpURLConnection open(android.content.Context p2, String p3)
    {
        IllegalStateException v3_3 = ((java.net.HttpURLConnection) new java.net.URL(p3).openConnection());
        v3_3.setConnectTimeout(10000);
        v3_3.setReadTimeout(30000);
        v3_3.setUseCaches(0);
        v3_3.setRequestProperty("Cache-Control", "no-cache");
        v3_3.setRequestProperty("User-Agent", new StringBuilder().append("AvalonLite/").append(cn.metty.avalon.Updater.ownVersion(p2)).toString());
        String v2_4 = v3_3.getResponseCode();
        if (v2_4 != 200) {
            throw new IllegalStateException(new StringBuilder().append("HTTP ").append(v2_4).toString());
        } else {
            return v3_3;
        }
    }

    static int ownVersion(android.content.Context p2)
    {
        try {
            return p2.getPackageManager().getPackageInfo(p2.getPackageName(), 0).versionCode;
        } catch (Exception v2) {
            return 0;
        }
    }

    private static String read(java.net.HttpURLConnection p7)
    {
        try {
            Throwable v0_0 = p7.getInputStream();
            try {
                String v1_3 = new byte[8192];
                StringBuilder v2_1 = new StringBuilder();
            } catch (String v1_2) {
                if (v0_0 != null) {
                    try {
                        v0_0.close();
                    } catch (Throwable v0_1) {
                        v1_2.addSuppressed(v0_1);
                    }
                }
                throw v1_2;
            }
            while(true) {
                int v3 = v0_0.read(v1_3);
                if (v3 <= 0) {
                    break;
                }
                v2_1.append(new String(v1_3, 0, v3, "UTF-8"));
            }
            String v1_0 = v2_1.toString();
            if (v0_0 != null) {
                v0_0.close();
            }
            p7.disconnect();
            return v1_0;
        } catch (Throwable v0_2) {
            p7.disconnect();
            throw v0_2;
        }
    }

    static void run(android.app.Activity p2, android.widget.TextView p3)
    {
        if (!cn.metty.avalon.Updater.busy) {
            cn.metty.avalon.Updater.busy = 1;
            new Thread(new cn.metty.avalon.Updater$1(p3, p2.getApplicationContext()), "avalon-update").start();
            return;
        } else {
            cn.metty.avalon.Updater.say(p3, "\u6b63\u5728\u5904\u7406\uff0c\u8bf7\u7a0d\u5019\u2026");
            return;
        }
    }

    private static void save(java.net.HttpURLConnection p4, java.io.File p5)
    {
        try {
            Throwable v0_0 = p4.getInputStream();
            try {
                Throwable v1_2 = new java.io.FileOutputStream(p5);
            } catch (Throwable v5_2) {
                if (v0_0 != null) {
                    try {
                        v0_0.close();
                    } catch (Throwable v0_1) {
                        v5_2.addSuppressed(v0_1);
                    }
                }
                throw v5_2;
            }
            try {
                Throwable v5_5 = new byte[131072];
            } catch (Throwable v5_1) {
                try {
                    v1_2.close();
                } catch (Throwable v1_1) {
                    v5_1.addSuppressed(v1_1);
                }
                throw v5_1;
            }
            while(true) {
                int v2 = v0_0.read(v5_5);
                if (v2 <= 0) {
                    break;
                }
                v1_2.write(v5_5, 0, v2);
            }
            v1_2.flush();
            v1_2.close();
            if (v0_0 != null) {
                v0_0.close();
            }
            p4.disconnect();
            return;
        } catch (Throwable v5_3) {
            p4.disconnect();
            throw v5_3;
        }
    }

    private static void say(android.widget.TextView p2, String p3)
    {
        if (p2 != null) {
            cn.metty.avalon.Updater.MAIN.post(new cn.metty.avalon.Updater$0(p2, p3));
            return;
        } else {
            return;
        }
    }

    private static String sha256(java.io.File p6)
    {
        Throwable v0_2 = java.security.MessageDigest.getInstance("SHA-256");
        int v1_2 = new java.io.FileInputStream(p6);
        try {
            String v6_6 = new byte[131072];
        } catch (String v6_1) {
            try {
                v1_2.close();
            } catch (Throwable v0_1) {
                v6_1.addSuppressed(v0_1);
            }
            throw v6_1;
        }
        while(true) {
            int v2_1 = v1_2.read(v6_6);
            if (v2_1 <= 0) {
                break;
            }
            v0_2.update(v6_6, 0, v2_1);
        }
        v1_2.close();
        String v6_3 = new StringBuilder();
        Throwable v0_3 = v0_2.digest();
        int v1_0 = v0_3.length;
        int v2_0 = 0;
        while (v2_0 < v1_0) {
            Object[] v5_1 = new Object[1];
            v5_1[0] = Byte.valueOf(v0_3[v2_0]);
            v6_3.append(String.format("%02x", v5_1));
            v2_0++;
        }
        return v6_3.toString();
    }

    private static String shortMessage(Exception p3)
    {
        String v0_0 = p3.getMessage();
        if ((v0_0 == null) || (v0_0.isEmpty())) {
            v0_0 = p3.getClass().getSimpleName();
        }
        if (v0_0.length() > 60) {
            v0_0 = new StringBuilder().append(v0_0.substring(0, 60)).append("\u2026").toString();
        }
        return v0_0;
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/WhitelistClient;
// ============================================================
package cn.metty.avalon;
public final class WhitelistClient {
    private static final String ACTION = "vehiclemonitor.aidl.WHITE_APPS_SERVICE";
    private static final int BATCH = 100;
    private static final String DESCRIPTOR = "com.desaysv.vehiclemonitor.aidl.WhiteAppsRemote";
    private static final java.util.concurrent.ExecutorService IPC = None;
    private static final android.os.Handler MAIN = None;
    private static final String PERMISSION = "com.desaysv.vehiclemonitor.WHITE_APPS_SERVICE";
    static final String VM_PKG = "com.desaysv.vehiclemonitor";

    static WhitelistClient()
    {
        cn.metty.avalon.WhitelistClient.MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
        cn.metty.avalon.WhitelistClient.IPC = java.util.concurrent.Executors.newSingleThreadExecutor();
        return;
    }

    private WhitelistClient()
    {
        return;
    }

    static synthetic android.content.pm.ServiceInfo access$000(android.content.Context p0)
    {
        return cn.metty.avalon.WhitelistClient.vendorService(p0);
    }

    static synthetic android.os.Handler access$100()
    {
        return cn.metty.avalon.WhitelistClient.MAIN;
    }

    static synthetic org.json.JSONObject access$200(boolean p0, String p1, java.util.List p2)
    {
        return cn.metty.avalon.WhitelistClient.result(p0, p1, p2);
    }

    static synthetic java.util.concurrent.ExecutorService access$300()
    {
        return cn.metty.avalon.WhitelistClient.IPC;
    }

    static void addAutomatic(android.content.Context p1, java.util.List p2, cn.metty.avalon.WhitelistClient$Report p3)
    {
        cn.metty.avalon.WhitelistClient.submit(p1, p2, p3, 1);
        return;
    }

    static void addManual(android.content.Context p1, java.util.List p2, cn.metty.avalon.WhitelistClient$Report p3)
    {
        cn.metty.avalon.WhitelistClient.submit(p1, p2, p3, 0);
        return;
    }

    static java.util.List collectInstalled(android.content.Context p3)
    {
        java.util.LinkedHashSet v0_1 = new java.util.LinkedHashSet();
        v0_1.add(p3.getPackageName());
        java.util.ArrayList v3_1 = p3.getPackageManager().getInstalledApplications(0).iterator();
        while (v3_1.hasNext()) {
            String v1_2 = ((android.content.pm.ApplicationInfo) v3_1.next());
            if ((v1_2.flags & 129) == 0) {
                v0_1.add(v1_2.packageName);
            }
        }
        return new java.util.ArrayList(v0_1);
    }

    static synthetic void lambda$submit$0(cn.metty.avalon.WhitelistClient$Report p3)
    {
        p3.accept(cn.metty.avalon.WhitelistClient.result(0, "\u5305\u540d\u683c\u5f0f\u6709\u8bef", new java.util.ArrayList()));
        return;
    }

    static synthetic void lambda$submit$1(android.content.Context p2, java.util.LinkedHashSet p3, cn.metty.avalon.WhitelistClient$Report p4, boolean p5)
    {
        new cn.metty.avalon.WhitelistClient$Request(p2, new java.util.ArrayList(p3), p4, p5).start();
        return;
    }

    static boolean managerPresent(android.content.Context p1)
    {
        int v0 = 0;
        try {
            if (cn.metty.avalon.WhitelistClient.vendorService(p1) != null) {
                v0 = 1;
            }
        } catch (RuntimeException v1) {
            return 0;
        }
        return v0;
    }

    private static org.json.JSONObject result(boolean p2, String p3, java.util.List p4)
    {
        org.json.JSONArray v0_1 = new org.json.JSONObject();
        try {
            org.json.JSONObject v2_4;
            if (p2 == null) {
                v2_4 = "unavailable";
            } else {
                v2_4 = "ok";
            }
        } catch (org.json.JSONObject v2_5) {
            throw new IllegalStateException(v2_5);
        }
        return v0_1.put("state", v2_4).put("message", p3).put("confirmed", new org.json.JSONArray(p4));
    }

    private static void submit(android.content.Context p3, java.util.List p4, cn.metty.avalon.WhitelistClient$Report p5, boolean p6)
    {
        android.os.Handler v3_1 = p3.getApplicationContext();
        java.util.LinkedHashSet v0_1 = new java.util.LinkedHashSet();
        if (p4 != null) {
            cn.metty.avalon.WhitelistClient$0 v4_4 = p4.iterator();
            while (v4_4.hasNext()) {
                String v1_3 = ((String) v4_4.next());
                if (!cn.metty.avalon.WhitelistClient.valid(v1_3)) {
                    cn.metty.avalon.WhitelistClient.MAIN.post(new cn.metty.avalon.WhitelistClient$0(p5));
                    return;
                } else {
                    v0_1.add(v1_3);
                }
            }
        }
        cn.metty.avalon.WhitelistClient.MAIN.post(new cn.metty.avalon.WhitelistClient$1(v3_1, v0_1, p5, p6));
        return;
    }

    private static boolean valid(String p1)
    {
        if ((p1 == 0) || ((!"android".equals(p1)) && (!p1.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")))) {
            int v1_1 = 0;
        } else {
            v1_1 = 1;
        }
        return v1_1;
    }

    private static android.content.pm.ServiceInfo vendorService(android.content.Context p3)
    {
        android.content.pm.ServiceInfo v3_3;
        android.content.pm.ServiceInfo v3_2 = p3.getPackageManager().resolveService(new android.content.Intent("vehiclemonitor.aidl.WHITE_APPS_SERVICE").setPackage("com.desaysv.vehiclemonitor"), 0);
        if (v3_2 != null) {
            v3_3 = v3_2.serviceInfo;
        } else {
            v3_3 = 0;
        }
        if ((v3_3 != null) && (("com.desaysv.vehiclemonitor".equals(v3_3.packageName)) && ((v3_3.exported) && ((v3_3.enabled) && ((v3_3.applicationInfo.enabled) && (((v3_3.applicationInfo.flags & 1) != 0) && ("com.desaysv.vehiclemonitor.WHITE_APPS_SERVICE".equals(v3_3.permission)))))))) {
            return v3_3;
        } else {
            return 0;
        }
    }
}


// ============================================================
// CLASS Lcn/metty/avalon/WhitelistScreen;
// ============================================================
package cn.metty.avalon;
final class WhitelistScreen {
    private final cn.metty.avalon.MainActivity a;
    private android.widget.TextView countState;
    private android.widget.TextView feedback;
    private android.widget.LinearLayout list;
    private final Runnable onBack;
    private final java.util.LinkedHashSet selected;
    private android.widget.TextView serviceState;
    private final cn.metty.avalon.UiKit ui;
    private boolean writing;

    WhitelistScreen(cn.metty.avalon.MainActivity p2, cn.metty.avalon.UiKit p3, Runnable p4)
    {
        this.selected = new java.util.LinkedHashSet();
        this.a = p2;
        this.ui = p3;
        this.onBack = p4;
        return;
    }

    private void divider(android.widget.LinearLayout p5)
    {
        android.view.View v0_1 = new android.view.View(this.a);
        v0_1.setBackgroundColor(this.ui.line);
        p5.addView(v0_1, new android.widget.LinearLayout$LayoutParams(-1, 1));
        return;
    }

    private void fillList()
    {
        this.list.removeAllViews();
        cn.metty.avalon.WhitelistScreen$0 v0_10 = new java.util.ArrayList();
        android.widget.TextView v1_3 = this.a.getPackageManager();
        java.util.Iterator v3_0 = v1_3.getInstalledApplications(0).iterator();
        while (v3_0.hasNext()) {
            int v4_1 = ((android.content.pm.ApplicationInfo) v3_0.next());
            if ((v4_1.flags & 129) == 0) {
                v0_10.add(v4_1);
            }
        }
        if (!v0_10.isEmpty()) {
            java.util.Iterator v3_3 = v0_10.iterator();
            while (v3_3.hasNext()) {
                android.content.pm.ApplicationInfo v6_2 = ((android.content.pm.ApplicationInfo) v3_3.next());
                android.widget.LinearLayout v8 = this.ui.row();
                this.ui.pad(v8, 14, 10, 14, 10);
                v8.setBackground(this.ui.round(this.ui.panel, this.ui.line, 1094713344));
                cn.metty.avalon.WhitelistScreen$0 v0_15 = new android.widget.LinearLayout$LayoutParams(-1, -2);
                v0_15.bottomMargin = this.ui.dp(1090519040);
                this.list.addView(v8, v0_15);
                android.widget.CheckBox v7_7 = new android.widget.CheckBox(this.a);
                v7_7.setChecked(this.selected.contains(v6_2.packageName));
                v7_7.setClickable(0);
                v7_7.setFocusable(0);
                v8.addView(v7_7, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1109393408), this.ui.dp(1109393408)));
                android.widget.LinearLayout v9_7 = this.ui.col();
                try {
                    cn.metty.avalon.WhitelistScreen$0 v0_23 = String.valueOf(v6_2.loadLabel(v1_3));
                } catch (cn.metty.avalon.WhitelistScreen$0 v0) {
                    v0_23 = v6_2.packageName;
                }
                v9_7.addView(this.ui.bold(v0_23, 1099431936, this.ui.ink));
                v9_7.addView(this.ui.text(v6_2.packageName, 1095761920, this.ui.muted));
                v8.addView(v9_7, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
                this.ui.press(v8);
                v8.setOnClickListener(new cn.metty.avalon.WhitelistScreen$0(this, v6_2, v7_7));
            }
            return;
        } else {
            this.list.addView(this.ui.text("\u8fd8\u6ca1\u6709\u7b2c\u4e09\u65b9\u5e94\u7528\u3002\u88c5\u5e94\u7528\u540e\u8fd9\u91cc\u4f1a\u81ea\u52a8\u51fa\u73b0\u3002", 1097859072, this.ui.muted), new android.widget.LinearLayout$LayoutParams(-1, -2));
            return;
        }
    }

    private void selectAll()
    {
        this.selected.clear();
        java.util.Iterator v0_4 = this.a.getPackageManager().getInstalledApplications(0).iterator();
        while (v0_4.hasNext()) {
            String v1_2 = ((android.content.pm.ApplicationInfo) v0_4.next());
            if ((v1_2.flags & 129) == 0) {
                this.selected.add(v1_2.packageName);
            }
        }
        this.fillList();
        this.refresh();
        return;
    }

    private void submit()
    {
        if (!this.writing) {
            if (cn.metty.avalon.WhitelistClient.managerPresent(this.a)) {
                android.os.Handler v0_8 = new java.util.ArrayList(this.selected);
                if (!v0_8.isEmpty()) {
                    this.writing = 1;
                    this.feedback.setText("\u6b63\u5728\u63d0\u4ea4\u7ed9\u539f\u5382\u7ba1\u5bb6\u2026");
                    cn.metty.avalon.WhitelistClient.addManual(this.a, v0_8, new cn.metty.avalon.WhitelistScreen$1(this));
                    this.a.main.postDelayed(new cn.metty.avalon.WhitelistScreen$2(this), 1500);
                    return;
                } else {
                    this.toast("\u5148\u5728\u5217\u8868\u91cc\u52fe\u9009\u5e94\u7528");
                    return;
                }
            } else {
                this.toast("\u6b64\u8bbe\u5907\u6ca1\u6709\u53ef\u7528\u7684\u539f\u5382\u767d\u540d\u5355\u670d\u52a1");
                return;
            }
        } else {
            return;
        }
    }

    private void toast(String p2)
    {
        this.a.report(p2);
        return;
    }

    android.view.View build()
    {
        void v0_0 = this;
        android.widget.LinearLayout v1_1 = this.ui.col();
        v1_1.setBackgroundColor(this.ui.bg);
        v1_1.setFocusableInTouchMode(1);
        android.widget.TextView v4_3 = this.ui.row();
        this.ui.pad(v4_3, 24, 12, 24, 6);
        android.widget.LinearLayout$LayoutParams v2_25 = this.ui.bold("\u2039", 1105199104, this.ui.ink);
        v2_25.setGravity(17);
        v2_25.setContentDescription("\u8fd4\u56de");
        v2_25.setBackground(v0_0.ui.round(this.ui.panelAlt, v0_0.ui.line, 1094713344));
        this.ui.press(v2_25);
        v2_25.setOnClickListener(new cn.metty.avalon.WhitelistScreen$3(this));
        v4_3.addView(v2_25, new android.widget.LinearLayout$LayoutParams(this.ui.dp(1111490560), this.ui.dp(1110441984)));
        this.ui.gap(v4_3, 14);
        v4_3.addView(v0_0.ui.bold("\u5e94\u7528\u767d\u540d\u5355", 1104150528, v0_0.ui.ink));
        v1_1.addView(v4_3, new android.widget.LinearLayout$LayoutParams(-1, -2));
        String v10_7 = this.ui.card();
        this.ui.pad(v10_7, 18, 14, 18, 12);
        android.widget.LinearLayout$LayoutParams v2_42 = new android.widget.LinearLayout$LayoutParams(-1, -2);
        v2_42.leftMargin = this.ui.dp(1103101952);
        v2_42.rightMargin = this.ui.dp(1103101952);
        v1_1.addView(v10_7, v2_42);
        cn.metty.avalon.UiKit v12_12 = this.ui.row();
        this.ui.pad(v12_12, 0, 6, 0, 6);
        v12_12.addView(this.ui.text("\u539f\u5382\u767d\u540d\u5355\u670d\u52a1", 1098907648, this.ui.muted), new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        this.serviceState = this.ui.bold("\u2014", 1098907648, this.ui.ink);
        v12_12.addView(this.serviceState);
        v10_7.addView(v12_12, new android.widget.LinearLayout$LayoutParams(-1, -2));
        void v0_1 = this.divider(v10_7);
        android.widget.ScrollView v13_1 = v0_1.ui.row();
        v0_1.ui.pad(v13_1, 0, 6, 0, 6);
        android.widget.LinearLayout$LayoutParams v2_9 = v0_1.ui.col();
        v2_9.addView(v0_1.ui.text("\u81ea\u52a8\u767d\u540d\u5355", 1098907648, v0_1.ui.muted));
        v2_9.addView(v0_1.ui.text("\u6bcf 15 \u5206\u949f\u5168\u91cf\u91cd\u653e + \u65b0\u88c5\u5373\u5165", 1095761920, v0_1.ui.muted));
        v13_1.addView(v2_9, new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        android.widget.LinearLayout$LayoutParams v2_11 = new android.widget.Switch(v0_1.a);
        v2_11.setChecked(cn.metty.avalon.GuardianService.auto(v0_1.a));
        v2_11.setContentDescription("\u81ea\u52a8\u767d\u540d\u5355");
        v2_11.setOnClickListener(new cn.metty.avalon.WhitelistScreen$4(v0_1, v2_11));
        v13_1.addView(v2_11);
        v10_7.addView(v13_1, new android.widget.LinearLayout$LayoutParams(-1, -2));
        void v0_2 = v0_1.divider(v10_7);
        android.widget.LinearLayout v18_0 = v0_2.ui.row();
        v0_2.ui.pad(v18_0, 0, 6, 0, 6);
        android.widget.LinearLayout$LayoutParams v2_17 = v18_0;
        v2_17.addView(v0_2.ui.text("\u5df2\u786e\u8ba4", 1098907648, v0_2.ui.muted), new android.widget.LinearLayout$LayoutParams(0, -2, 1065353216));
        v0_2.countState = v0_2.ui.bold("0 \u9879", 1098907648, v0_2.ui.ink);
        v2_17.addView(v0_2.countState);
        v10_7.addView(v2_17, new android.widget.LinearLayout$LayoutParams(-1, -2));
        v0_2.feedback = v0_2.ui.text("", 1096810496, v0_2.ui.muted);
        v0_2.ui.pad(v0_2.feedback, 24, 10, 24, 0);
        v1_1.addView(v0_2.feedback, new android.widget.LinearLayout$LayoutParams(-1, -2));
        android.widget.LinearLayout v18_2 = v0_2.ui.row();
        v0_2.ui.pad(v18_2, 24, 10, 24, 6);
        android.widget.LinearLayout$LayoutParams v2_24 = v18_2;
        android.widget.TextView v4_31 = v0_2.ui.bold("\u5168\u9009\u7b2c\u4e09\u65b9", 1098907648, v0_2.ui.accent);
        v4_31.setGravity(17);
        v4_31.setBackground(v0_2.ui.round(v0_2.ui.accentSoft, v0_2.ui.line, 1094713344));
        v0_2.ui.press(v4_31);
        v4_31.setOnClickListener(new cn.metty.avalon.WhitelistScreen$5(v0_2));
        v2_24.addView(v4_31, new android.widget.LinearLayout$LayoutParams(0, v0_2.ui.dp(1110966272), 1065353216));
        v0_2.ui.gap(v2_24, 12);
        android.widget.TextView v4_34 = v0_2.ui.bold("\u63d0\u4ea4\u6240\u9009", 1098907648, v0_2.ui.ink);
        v4_34.setGravity(17);
        v4_34.setBackground(v0_2.ui.round(v0_2.ui.panelAlt, v0_2.ui.line, 1094713344));
        v0_2.ui.press(v4_34);
        v4_34.setOnClickListener(new cn.metty.avalon.WhitelistScreen$6(v0_2));
        v2_24.addView(v4_34, new android.widget.LinearLayout$LayoutParams(0, v0_2.ui.dp(1110966272), 1065353216));
        v1_1.addView(v2_24, new android.widget.LinearLayout$LayoutParams(-1, -2));
        android.widget.ScrollView v13_5 = new android.widget.ScrollView(v0_2.a);
        v13_5.setFillViewport(0);
        v0_2.ui.pad(v13_5, 24, 6, 24, 16);
        v0_2.list = v0_2.ui.col();
        v13_5.addView(v0_2.list, new android.widget.LinearLayout$LayoutParams(-1, -2));
        v1_1.addView(v13_5, new android.widget.LinearLayout$LayoutParams(-1, 0, 1065353216));
        v0_2.fillList().refresh();
        return v1_1;
    }

    synthetic void lambda$build$0$cn-metty-avalon-WhitelistScreen(android.view.View p1)
    {
        this.onBack.run();
        return;
    }

    synthetic void lambda$build$1$cn-metty-avalon-WhitelistScreen(android.widget.Switch p3, android.view.View p4)
    {
        String v3_2;
        String v3_1 = p3.isChecked();
        this.a.getSharedPreferences("avalon", 0).edit().putBoolean("guardian", v3_1).apply();
        cn.metty.avalon.GuardianService.sync(this.a);
        if (v3_1 == null) {
            v3_2 = "\u81ea\u52a8\u767d\u540d\u5355\u5df2\u5173\u95ed";
        } else {
            v3_2 = "\u81ea\u52a8\u767d\u540d\u5355\u5df2\u5f00\u542f";
        }
        this.toast(v3_2);
        this.refresh();
        return;
    }

    synthetic void lambda$build$2$cn-metty-avalon-WhitelistScreen(android.view.View p1)
    {
        this.selectAll();
        this.toast("\u5df2\u5168\u9009\u5f85\u63d0\u4ea4");
        return;
    }

    synthetic void lambda$build$3$cn-metty-avalon-WhitelistScreen(android.view.View p1)
    {
        this.submit();
        return;
    }

    synthetic void lambda$fillList$0$cn-metty-avalon-WhitelistScreen(android.content.pm.ApplicationInfo p2, android.widget.CheckBox p3, android.view.View p4)
    {
        if (!this.selected.remove(p2.packageName)) {
            this.selected.add(p2.packageName);
        }
        p3.setChecked(this.selected.contains(p2.packageName));
        this.refresh();
        return;
    }

    synthetic void lambda$submit$0$cn-metty-avalon-WhitelistScreen(org.json.JSONObject p4)
    {
        this.a.report(p4.optString("message", "\u539f\u5382\u670d\u52a1\u672a\u8fd4\u56de\u7ed3\u679c"));
        return;
    }

    synthetic void lambda$submit$1$cn-metty-avalon-WhitelistScreen()
    {
        this.writing = 0;
        this.refresh();
        return;
    }

    void refresh()
    {
        if (this.serviceState != null) {
            String v2_13;
            String v0_4 = cn.metty.avalon.WhitelistClient.managerPresent(this.a);
            if (v0_4 == null) {
                v2_13 = "\u4e0d\u53ef\u7528";
            } else {
                v2_13 = "\u53ef\u7528";
            }
            String v2_1;
            this.serviceState.setText(v2_13);
            String v2_0 = this.ui;
            if (v0_4 == null) {
                v2_1 = v2_0.warn;
            } else {
                v2_1 = v2_0.ok;
            }
            this.serviceState.setTextColor(v2_1);
            this.countState.setText(new StringBuilder().append(cn.metty.avalon.GuardianService.confirmedCount(this.a)).append(" \u9879").toString());
            if (!this.writing) {
                String v0_8;
                android.widget.TextView v1_3 = this.feedback;
                if (!this.selected.isEmpty()) {
                    v0_8 = new StringBuilder().append("\u5df2\u9009 ").append(this.selected.size()).append(" \u9879\u5f85\u63d0\u4ea4").toString();
                } else {
                    if (v0_4 == null) {
                        v0_8 = "\u6b64\u8bbe\u5907\u672a\u63d0\u4f9b\u539f\u5382\u767d\u540d\u5355\u670d\u52a1\uff08\u4e0d\u662f SWX157 \u56fa\u4ef6\uff1f\uff09";
                    } else {
                        v0_8 = "\u52fe\u9009\u8981\u52a0\u5165\u539f\u5382\u767d\u540d\u5355\u7684\u5e94\u7528\uff0c\u6216\u76f4\u63a5\u4f9d\u8d56\u81ea\u52a8\u767d\u540d\u5355\u3002";
                    }
                }
                v1_3.setText(v0_8);
            }
            return;
        } else {
            return;
        }
    }
}


// ============================================================
// CLASS Lcom/android/tools/r8/annotations/LambdaMethod;
// ============================================================
package com.android.tools.r8.annotations;
public interface synthetic annotation LambdaMethod implements java.lang.annotation.Annotation {

    public abstract String holder();

    public abstract String method();

    public abstract String proto();
}


// ============================================================
// CLASS Lcom/autoai/appstore/home/ui/MainActivity;
// ============================================================
package com.autoai.appstore.home.ui;
public class MainActivity extends cn.metty.avalon.MainActivity {

    public MainActivity()
    {
        return;
    }
}
