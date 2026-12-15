
// ==== Lcn/metty/avalon/AutoService$0; ====
package cn.metty.avalon;
public final synthetic class AutoService$0 implements java.lang.Runnable {

    public synthetic AutoService$0()
    {
        return;
    }

    public final void run()
    {
        cn.metty.avalon.AutoService.lambda$onServiceConnected$0();
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$0; ====
package cn.metty.avalon;
public final synthetic class MainActivity$0 implements android.widget.CompoundButton$OnCheckedChangeListener {
    public final synthetic java.util.function.Consumer f$0;

    public synthetic MainActivity$0(java.util.function.Consumer p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onCheckedChanged(android.widget.CompoundButton p2, boolean p3)
    {
        cn.metty.avalon.MainActivity.lambda$switchRow$0(this.f$0, p2, p3);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$10; ====
package cn.metty.avalon;
public final synthetic class MainActivity$10 implements java.lang.Runnable {
    public final synthetic android.content.Context f$0;

    public synthetic MainActivity$10(android.content.Context p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.lambda$onCreate$0(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$11; ====
package cn.metty.avalon;
public final synthetic class MainActivity$11 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;
    public final synthetic String f$1;

    public synthetic MainActivity$11(cn.metty.avalon.MainActivity p1, String p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$report$0$cn-metty-avalon-MainActivity(this.f$1);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$12; ====
package cn.metty.avalon;
public final synthetic class MainActivity$12 implements java.util.function.Consumer {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$12(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void accept(Object p2)
    {
        this.f$0.lambda$leftPane$0$cn-metty-avalon-MainActivity(((Boolean) p2));
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$13; ====
package cn.metty.avalon;
public final synthetic class MainActivity$13 implements java.util.function.Consumer {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$13(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void accept(Object p2)
    {
        this.f$0.lambda$leftPane$1$cn-metty-avalon-MainActivity(((Boolean) p2));
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$1; ====
package cn.metty.avalon;
 class MainActivity$1 implements java.lang.Runnable {
    final synthetic cn.metty.avalon.MainActivity this$0;

    MainActivity$1(cn.metty.avalon.MainActivity p1)
    {
        this.this$0 = p1;
        return;
    }

    public void run()
    {
        if (!this.this$0.isDestroyed()) {
            android.os.Handler v0_6 = new java.util.Date();
            if (cn.metty.avalon.MainActivity.access$000(this.this$0) != null) {
                cn.metty.avalon.MainActivity.access$000(this.this$0).setText(new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(v0_6));
            }
            if (cn.metty.avalon.MainActivity.access$100(this.this$0) != null) {
                cn.metty.avalon.MainActivity.access$100(this.this$0).setText(new java.text.SimpleDateFormat("M\u6708d\u65e5 EEEE", java.util.Locale.CHINA).format(v0_6));
            }
            this.this$0.main.postDelayed(this, 15000);
            return;
        } else {
            return;
        }
    }
}

// ==== Lcn/metty/avalon/MainActivity$2; ====
package cn.metty.avalon;
 class MainActivity$2 implements java.lang.Runnable {
    final synthetic cn.metty.avalon.MainActivity this$0;

    MainActivity$2(cn.metty.avalon.MainActivity p1)
    {
        this.this$0 = p1;
        return;
    }

    public void run()
    {
        long v1_1 = this.this$0;
        if (!this.this$0.isDestroyed()) {
            cn.metty.avalon.MainActivity.access$300(v1_1);
            long v1_2 = this.this$0;
            if (!cn.metty.avalon.AutoService.running) {
                cn.metty.avalon.MainActivity.access$202(v1_2, 0);
                cn.metty.avalon.MainActivity.access$300(this.this$0);
            } else {
                v1_2.main.postDelayed(this, 1000);
            }
            return;
        } else {
            cn.metty.avalon.MainActivity.access$202(v1_1, 0);
            return;
        }
    }
}

// ==== Lcn/metty/avalon/MainActivity$3; ====
package cn.metty.avalon;
public final synthetic class MainActivity$3 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$3(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.$r8$lambda$sjREzvlzoy-smtuH8cItT8k0lNU(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$4; ====
package cn.metty.avalon;
public final synthetic class MainActivity$4 implements android.view.View$OnClickListener {
    public final synthetic Runnable f$0;

    public synthetic MainActivity$4(Runnable p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onClick(android.view.View p2)
    {
        cn.metty.avalon.MainActivity.lambda$menuCard$0(this.f$0, p2);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$5; ====
package cn.metty.avalon;
public final synthetic class MainActivity$5 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$5(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.$r8$lambda$LD4pLTBg5VqgqWW1Pw7o12KXJkU(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$6; ====
package cn.metty.avalon;
public final synthetic class MainActivity$6 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$6(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.$r8$lambda$m0kxJJOp--45w-8SZzJ7TDaPJOU(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$7; ====
package cn.metty.avalon;
public final synthetic class MainActivity$7 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$7(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.$r8$lambda$sbOXufeMnaZ8gnECAbNaDKB38Oo(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$8; ====
package cn.metty.avalon;
public final synthetic class MainActivity$8 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$8(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.MainActivity.$r8$lambda$OnDgy9pWvFuVbwDle3tYR34YacU(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/MainActivity$9; ====
package cn.metty.avalon;
public final synthetic class MainActivity$9 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.MainActivity f$0;

    public synthetic MainActivity$9(cn.metty.avalon.MainActivity p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$showMenu$0$cn-metty-avalon-MainActivity();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$0; ====
package cn.metty.avalon;
public final synthetic class OverlayService$0 implements java.util.Comparator {
    public final synthetic java.text.Collator f$0;

    public synthetic OverlayService$0(java.text.Collator p1)
    {
        this.f$0 = p1;
        return;
    }

    public final int compare(Object p2, Object p3)
    {
        return cn.metty.avalon.OverlayService.lambda$loadApps$1(this.f$0, ((cn.metty.avalon.OverlayService$App) p2), ((cn.metty.avalon.OverlayService$App) p3));
    }
}

// ==== Lcn/metty/avalon/OverlayService$10; ====
package cn.metty.avalon;
public final synthetic class OverlayService$10 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$10(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildRing$3$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$11; ====
package cn.metty.avalon;
public final synthetic class OverlayService$11 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$11(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$sendBackKeepingRing$0$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$12; ====
package cn.metty.avalon;
public final synthetic class OverlayService$12 implements android.view.View$OnClickListener {
    public final synthetic Runnable f$0;

    public synthetic OverlayService$12(Runnable p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onClick(android.view.View p2)
    {
        cn.metty.avalon.OverlayService.lambda$button$0(this.f$0, p2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$13; ====
package cn.metty.avalon;
public final synthetic class OverlayService$13 implements android.view.View$OnClickListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic cn.metty.avalon.OverlayService$App f$1;

    public synthetic OverlayService$13(cn.metty.avalon.OverlayService p1, cn.metty.avalon.OverlayService$App p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void onClick(android.view.View p3)
    {
        this.f$0.lambda$appGrid$0$cn-metty-avalon-OverlayService(this.f$1, p3);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$14; ====
package cn.metty.avalon;
public final synthetic class OverlayService$14 implements android.view.View$OnLayoutChangeListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic android.view.View f$1;

    public synthetic OverlayService$14(cn.metty.avalon.OverlayService p1, android.view.View p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void onLayoutChange(android.view.View p12, int p13, int p14, int p15, int p16, int p17, int p18, int p19, int p20)
    {
        this.f$0.lambda$measureUsableArea$0$cn-metty-avalon-OverlayService(this.f$1, p12, p13, p14, p15, p16, p17, p18, p19, p20);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$15; ====
package cn.metty.avalon;
public final synthetic class OverlayService$15 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic android.view.View f$1;

    public synthetic OverlayService$15(cn.metty.avalon.OverlayService p1, android.view.View p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$measureUsableArea$1$cn-metty-avalon-OverlayService(this.f$1);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$16; ====
package cn.metty.avalon;
public final synthetic class OverlayService$16 implements android.view.View$OnClickListener {
    public final synthetic Runnable f$0;

    public synthetic OverlayService$16(Runnable p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onClick(android.view.View p2)
    {
        cn.metty.avalon.OverlayService.lambda$ringItem$0(this.f$0, p2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$17; ====
package cn.metty.avalon;
public final synthetic class OverlayService$17 implements android.view.View$OnClickListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$17(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onClick(android.view.View p2)
    {
        this.f$0.lambda$present$0$cn-metty-avalon-OverlayService(p2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$18; ====
package cn.metty.avalon;
public final synthetic class OverlayService$18 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic android.widget.FrameLayout f$1;

    public synthetic OverlayService$18(cn.metty.avalon.OverlayService p1, android.widget.FrameLayout p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$close$0$cn-metty-avalon-OverlayService(this.f$1);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$19; ====
package cn.metty.avalon;
public final synthetic class OverlayService$19 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$19(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildGrid$0$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$1; ====
package cn.metty.avalon;
 class OverlayService$1 extends android.database.ContentObserver {
    final synthetic cn.metty.avalon.OverlayService this$0;

    OverlayService$1(cn.metty.avalon.OverlayService p1, android.os.Handler p2)
    {
        this.this$0 = p1;
        super(p2);
        return;
    }

    public void onChange(boolean p3)
    {
        cn.metty.avalon.OverlayService v3_5 = cn.metty.avalon.OverlayService.access$000(this.this$0);
        if (cn.metty.avalon.OverlayService.access$100(this.this$0) != v3_5) {
            cn.metty.avalon.OverlayService.access$102(this.this$0, v3_5);
            if ((cn.metty.avalon.OverlayService.access$200(this.this$0) != 0) && (!cn.metty.avalon.OverlayService.access$300(this.this$0))) {
                cn.metty.avalon.OverlayService.access$400(this.this$0, cn.metty.avalon.OverlayService.access$200(this.this$0), 0);
            }
        }
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$20; ====
package cn.metty.avalon;
public final synthetic class OverlayService$20 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$20(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildGrid$1$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$21; ====
package cn.metty.avalon;
public final synthetic class OverlayService$21 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$21(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildGrid$2$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$22; ====
package cn.metty.avalon;
public final synthetic class OverlayService$22 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic cn.metty.avalon.OverlayService$PageStrip f$1;

    public synthetic OverlayService$22(cn.metty.avalon.OverlayService p1, cn.metty.avalon.OverlayService$PageStrip p2)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildGrid$3$cn-metty-avalon-OverlayService(this.f$1);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$23; ====
package cn.metty.avalon;
public final synthetic class OverlayService$23 implements android.animation.ValueAnimator$AnimatorUpdateListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$23(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onAnimationUpdate(android.animation.ValueAnimator p2)
    {
        this.f$0.lambda$dock$0$cn-metty-avalon-OverlayService(p2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$2; ====
package cn.metty.avalon;
 class OverlayService$2 extends android.content.BroadcastReceiver {
    final synthetic cn.metty.avalon.OverlayService this$0;

    OverlayService$2(cn.metty.avalon.OverlayService p1)
    {
        this.this$0 = p1;
        return;
    }

    public void onReceive(android.content.Context p1, android.content.Intent p2)
    {
        cn.metty.avalon.OverlayService.access$500(this.this$0);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$3; ====
package cn.metty.avalon;
 class OverlayService$3 extends android.widget.FrameLayout {
    final synthetic cn.metty.avalon.OverlayService this$0;

    OverlayService$3(cn.metty.avalon.OverlayService p1, android.content.Context p2)
    {
        this.this$0 = p1;
        super(p2);
        return;
    }

    public boolean dispatchKeyEvent(android.view.KeyEvent p3)
    {
        if (p3.getKeyCode() != 4) {
            return super.dispatchKeyEvent(p3);
        } else {
            if (p3.getAction() == 1) {
                cn.metty.avalon.OverlayService.access$1800(this.this$0, 1);
            }
            return 1;
        }
    }
}

// ==== Lcn/metty/avalon/OverlayService$4; ====
package cn.metty.avalon;
public final synthetic class OverlayService$4 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic int f$1;
    public final synthetic java.util.List f$2;
    public final synthetic boolean f$3;

    public synthetic OverlayService$4(cn.metty.avalon.OverlayService p1, int p2, java.util.List p3, boolean p4)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        this.f$2 = p3;
        this.f$3 = p4;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$loadApps$2$cn-metty-avalon-OverlayService(this.f$1, this.f$2, this.f$3);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$5; ====
package cn.metty.avalon;
public final synthetic class OverlayService$5 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;
    public final synthetic int f$1;
    public final synthetic int f$2;

    public synthetic OverlayService$5(cn.metty.avalon.OverlayService p1, int p2, int p3)
    {
        this.f$0 = p1;
        this.f$1 = p2;
        this.f$2 = p3;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$loadApps$0$cn-metty-avalon-OverlayService(this.f$1, this.f$2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$6; ====
package cn.metty.avalon;
public final synthetic class OverlayService$6 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$6(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildRing$0$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$7; ====
package cn.metty.avalon;
public final synthetic class OverlayService$7 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$7(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildRing$1$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$8; ====
package cn.metty.avalon;
public final synthetic class OverlayService$8 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$8(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$buildRing$2$cn-metty-avalon-OverlayService();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$9; ====
package cn.metty.avalon;
public final synthetic class OverlayService$9 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$9(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        cn.metty.avalon.OverlayService.$r8$lambda$0CfFNi6NcO0p9v9xy_HztcVMkhI(this.f$0);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$App; ====
package cn.metty.avalon;
final class OverlayService$App {
    final android.content.ComponentName component;
    android.graphics.Bitmap icon;
    final String label;

    OverlayService$App(android.content.ComponentName p1, String p2)
    {
        this.component = p1;
        this.label = p2;
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$Glyph; ====
package cn.metty.avalon;
final class OverlayService$Glyph extends android.view.View {
    final int id;
    final android.graphics.Paint p;
    final synthetic cn.metty.avalon.OverlayService this$0;

    OverlayService$Glyph(cn.metty.avalon.OverlayService p2, int p3)
    {
        this.this$0 = p2;
        super(p2);
        super.p = new android.graphics.Paint(1);
        super.id = p3;
        return;
    }

    protected void onDraw(android.graphics.Canvas p13)
    {
        p13.save();
        p13.scale((((float) this.getWidth()) / 1103101952), (((float) this.getHeight()) / 1103101952));
        this.p.setColor(cn.metty.avalon.OverlayService.access$1900(this.this$0));
        this.p.setStrokeWidth(1072064102);
        this.p.setStrokeCap(android.graphics.Paint$Cap.ROUND);
        this.p.setStrokeJoin(android.graphics.Paint$Join.ROUND);
        this.p.setStyle(android.graphics.Paint$Style.STROKE);
        if (this.id != 0) {
            if (this.id != 1) {
                if (this.id != 4) {
                    if (this.id != 2) {
                        p13.drawRoundRect(1082130432, 1090519040, 1101004800, 1101529088, 1075419546, 1075419546, this.p);
                        p13.drawArc(1090519040, 1077936128, 1098907648, 1095761920, 1127481344, 1127481344, 0, this.p);
                    } else {
                        float v1_16 = new android.graphics.Path();
                        v1_16.moveTo(1094713344, 1084227584);
                        v1_16.lineTo(1084227584, 1094713344);
                        v1_16.lineTo(1094713344, 1100480512);
                        v1_16.moveTo(1086324736, 1094713344);
                        v1_16.lineTo(1101529088, 1094713344);
                        p13.drawPath(v1_16, this.p);
                    }
                } else {
                    p13.drawCircle(1094713344, 1086324736, 1074580685, this.p);
                    p13.drawCircle(1084227584, 1099431936, 1074580685, this.p);
                    p13.drawCircle(1100480512, 1099431936, 1074580685, this.p);
                    p13.drawLine(1093664768, 1090519040, 1086324736, 1097859072, this.p);
                    p13.drawLine(1095761920, 1090519040, 1099956224, 1097859072, this.p);
                }
            } else {
                float v1_23 = new android.graphics.Path();
                v1_23.moveTo(1073741824, 1093664768);
                v1_23.lineTo(1094713344, 1077936128);
                v1_23.lineTo(1102053376, 1093664768);
                v1_23.moveTo(1084227584, 1092616192);
                v1_23.lineTo(1084227584, 1101529088);
                v1_23.lineTo(1092616192, 1101529088);
                v1_23.lineTo(1092616192, 1097859072);
                v1_23.lineTo(1096810496, 1097859072);
                v1_23.lineTo(1096810496, 1101529088);
                v1_23.lineTo(1100480512, 1101529088);
                v1_23.lineTo(1100480512, 1092616192);
                p13.drawPath(v1_23, this.p);
            }
        } else {
            int v9 = 3;
            while (v9 <= 13) {
                int v11 = 3;
                while (v11 <= 13) {
                    p13.drawRoundRect(((float) v11), ((float) v9), ((float) (v11 + 7)), ((float) (v9 + 7)), 1071225242, 1071225242, this.p);
                    v11 += 10;
                }
                v9 += 10;
            }
        }
        p13.restore();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$Orb$0; ====
package cn.metty.avalon;
public final synthetic class OverlayService$Orb$0 implements java.lang.Runnable {
    public final synthetic cn.metty.avalon.OverlayService$Orb f$0;

    public synthetic OverlayService$Orb$0(cn.metty.avalon.OverlayService$Orb p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void run()
    {
        this.f$0.lambda$new$0$cn-metty-avalon-OverlayService$Orb();
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$Orb$1; ====
package cn.metty.avalon;
public final synthetic class OverlayService$Orb$1 implements android.view.View$OnClickListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$Orb$1(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final void onClick(android.view.View p2)
    {
        cn.metty.avalon.OverlayService$Orb.lambda$new$1(this.f$0, p2);
        return;
    }
}

// ==== Lcn/metty/avalon/OverlayService$Orb$2; ====
package cn.metty.avalon;
public final synthetic class OverlayService$Orb$2 implements android.view.View$OnLongClickListener {
    public final synthetic cn.metty.avalon.OverlayService f$0;

    public synthetic OverlayService$Orb$2(cn.metty.avalon.OverlayService p1)
    {
        this.f$0 = p1;
        return;
    }

    public final boolean onLongClick(android.view.View p2)
    {
        return cn.metty.avalon.OverlayService$Orb.lambda$new$2(this.f$0, p2);
    }
}

// ==== Lcn/metty/avalon/OverlayService$Orb; ====
package cn.metty.avalon;
final class OverlayService$Orb extends android.widget.ImageView {
    private int baseX;
    private int baseY;
    private float downX;
    private float downY;
    private boolean held;
    private final Runnable hold;
    private boolean moved;
    private boolean pressed;
    private final int slop;
    final synthetic cn.metty.avalon.OverlayService this$0;

    OverlayService$Orb(cn.metty.avalon.OverlayService p5)
    {
        this.this$0 = p5;
        super(p5);
        super.slop = android.view.ViewConfiguration.get(super.this$0).getScaledTouchSlop();
        super.hold = new cn.metty.avalon.OverlayService$Orb$0(super);
        try {
            Throwable v0_7 = p5.getAssets().open(new StringBuilder().append("orbs/").append(cn.metty.avalon.OverlayService.access$700(cn.metty.avalon.OverlayService.access$600(p5).getInt("orb_skin", 4), 1, 4)).append(".png").toString());
            try {
                super.setImageBitmap(android.graphics.BitmapFactory.decodeStream(v0_7));
            } catch (Throwable v1_4) {
                if (v0_7 != null) {
                    try {
                        v0_7.close();
                    } catch (Throwable v0_9) {
                        v1_4.addSuppressed(v0_9);
                    }
                }
                throw v1_4;
            }
            if (v0_7 == null) {
                super.setScaleType(android.widget.ImageView$ScaleType.FIT_CENTER);
                super.setContentDescription("Avalon \u60ac\u6d6e\u7403\uff0c\u8f7b\u70b9\u6253\u5f00\u5e94\u7528\uff0c\u957f\u6309\u6253\u5f00\u5feb\u6377\u83dc\u5355");
                super.setOnClickListener(new cn.metty.avalon.OverlayService$Orb$1(p5));
                super.setOnLongClickListener(new cn.metty.avalon.OverlayService$Orb$2(p5));
                return;
            } else {
                v0_7.close();
                super.setScaleType(android.widget.ImageView$ScaleType.FIT_CENTER);
                super.setContentDescription("Avalon \u60ac\u6d6e\u7403\uff0c\u8f7b\u70b9\u6253\u5f00\u5e94\u7528\uff0c\u957f\u6309\u6253\u5f00\u5feb\u6377\u83dc\u5355");
                super.setOnClickListener(new cn.metty.avalon.OverlayService$Orb$1(p5));
                super.setOnLongClickListener(new cn.metty.avalon.OverlayService$Orb$2(p5));
                return;
            }
        } catch (Throwable v0) {
            super.setImageDrawable(p5.getApplicationInfo().loadIcon(p5.getPackageManager()));
            super.setScaleType(android.widget.ImageView$ScaleType.FIT_CENTER);
            super.setContentDescription("Avalon \u60ac\u6d6e\u7403\uff0c\u8f7b\u70b9\u6253\u5f00\u5e94\u7528\uff0c\u957f\u6309\u6253\u5f00\u5feb\u6377\u83dc\u5355");
            super.setOnClickListener(new cn.metty.avalon.OverlayService$Orb$1(p5));
            super.setOnLongClickListener(new cn.metty.avalon.OverlayService$Orb$2(p5));
            return;
        }
    }

    static synthetic void lambda$new$1(cn.metty.avalon.OverlayService p1, android.view.View p2)
    {
        cn.metty.avalon.OverlayService.access$802(p1, 0);
        cn.metty.avalon.OverlayService.access$400(p1, 2, 1);
        return;
    }

    static synthetic boolean lambda$new$2(cn.metty.avalon.OverlayService p0, android.view.View p1)
    {
        cn.metty.avalon.OverlayService.access$400(p0, 1, 1);
        return 1;
    }

    private void pressScale(float p3)
    {
        this.animate().cancel();
        this.animate().scaleX(p3).scaleY(p3).setDuration(95).setInterpolator(cn.metty.avalon.OverlayService.access$900()).start();
        return;
    }

    synthetic void lambda$new$0$cn-metty-avalon-OverlayService$Orb()
    {
        if ((this.pressed) && ((!this.moved) && (this.isAttachedToWindow()))) {
            this.held = 1;
            this.performHapticFeedback(0);
            this.performLongClick();
            return;
        } else {
            return;
        }
    }

    protected void onDetachedFromWindow()
    {
        this.pressed = 0;
        this.removeCallbacks(this.hold);
        this.animate().cancel();
        super.onDetachedFromWindow();
        return;
    }

    public boolean onTouchEvent(android.view.MotionEvent p9)
    {
        switch (p9.getActionMasked()) {
            case 0:
                cn.metty.avalon.OverlayService.access$1000(this.this$0);
                this.pressed = 1;
                this.held = 0;
                this.moved = 0;
                this.downX = p9.getRawX();
                this.downY = p9.getRawY();
                this.baseX = cn.metty.avalon.OverlayService.access$1100(this.this$0).x;
                this.baseY = cn.metty.avalon.OverlayService.access$1100(this.this$0).y;
                this.pressScale(1064346583);
                this.postDelayed(this.hold, ((long) android.view.ViewConfiguration.getLongPressTimeout()));
                return 1;
            case 1:
                this.removeCallbacks(this.hold);
                this.pressScale(1065353216);
                if ((!this.pressed) || (!this.moved)) {
                    if ((this.pressed) && (!this.held)) {
                        this.performClick();
                    }
                } else {
                    cn.metty.avalon.OverlayService.access$1700(this.this$0);
                }
                this.pressed = 0;
                return 1;
            case 2:
                if ((this.pressed) && (!this.held)) {
                    android.view.WindowManager$LayoutParams v0_7 = (p9.getRawX() - this.downX);
                    cn.metty.avalon.OverlayService v9_13 = (p9.getRawY() - this.downY);
                    if ((!this.moved) && (Math.hypot(((double) v0_7), ((double) v9_13)) > ((double) this.slop))) {
                        this.moved = 1;
                        this.removeCallbacks(this.hold);
                        this.pressScale(1065353216);
                    }
                    if (this.moved) {
                        cn.metty.avalon.OverlayService.access$1100(this.this$0).x = cn.metty.avalon.OverlayService.access$700((this.baseX + Math.round(v0_7)), cn.metty.avalon.OverlayService.access$1200(this.this$0), cn.metty.avalon.OverlayService.access$1300(this.this$0));
                        cn.metty.avalon.OverlayService.access$1100(this.this$0).y = cn.metty.avalon.OverlayService.access$700((this.baseY + Math.round(v9_13)), cn.metty.avalon.OverlayService.access$1400(this.this$0), cn.metty.avalon.OverlayService.access$1500(this.this$0));
                        cn.metty.avalon.OverlayService.access$1600(this.this$0);
                    }
                    return 1;
                } else {
                    return 1;
                }
            case 3:
            case 5:
                this.removeCallbacks(this.hold);
                this.pressScale(1065353216);
                if ((this.pressed) && (this.moved)) {
                    cn.metty.avalon.OverlayService.access$1700(this.this$0);
                }
                this.pressed = 0;
                return 1;
            case 4:
            default:
                return 1;
        }
    }
}

// ==== Lcn/metty/avalon/OverlayService$PageStrip; ====
package cn.metty.avalon;
final class OverlayService$PageStrip extends android.widget.HorizontalScrollView {
    float down;
    final int pageHeight;
    final int pageWidth;
    final int slop;
    int start;
    final synthetic cn.metty.avalon.OverlayService this$0;
    final android.widget.LinearLayout track;

    OverlayService$PageStrip(cn.metty.avalon.OverlayService p5, int p6, int p7)
    {
        this.this$0 = p5;
        super(p5);
        super.slop = android.view.ViewConfiguration.get(super.this$0).getScaledTouchSlop();
        super.pageWidth = p6;
        super.pageHeight = p7;
        android.widget.FrameLayout$LayoutParams v0_0 = 0;
        super.setHorizontalScrollBarEnabled(0);
        super.setOverScrollMode(2);
        super.track = new android.widget.LinearLayout(p5);
        super.track.setOrientation(0);
        while (v0_0 < cn.metty.avalon.OverlayService.access$2000(p5)) {
            super.track.addView(new android.widget.FrameLayout(p5), new android.widget.LinearLayout$LayoutParams(p6, p7));
            v0_0++;
        }
        super.addView(super.track, new android.widget.FrameLayout$LayoutParams(-2, p7));
        super.populate(cn.metty.avalon.OverlayService.access$800(p5));
        return;
    }

    public boolean dispatchTouchEvent(android.view.MotionEvent p7)
    {
        int v0_0 = p7.getActionMasked();
        if (v0_0 == 0) {
            this.down = p7.getX();
            this.start = cn.metty.avalon.OverlayService.access$800(this.this$0);
        }
        boolean v1_0 = super.dispatchTouchEvent(p7);
        if ((v0_0 != 1) || (cn.metty.avalon.OverlayService.access$2200(this.this$0) != this)) {
            if ((v0_0 != 3) || (cn.metty.avalon.OverlayService.access$2200(this.this$0) != this)) {
            } else {
                cn.metty.avalon.OverlayService.access$2400(this.this$0, this.start, 1);
            }
        } else {
            int v7_6 = (p7.getX() - this.down);
            if (Math.abs(v7_6) <= ((float) this.slop)) {
            } else {
                int v3_8 = this.start;
                if (Math.abs(v7_6) > Math.min(((float) cn.metty.avalon.OverlayService.access$2300(this.this$0, 1108344832)), (((float) this.pageWidth) * 1039516303))) {
                    int v7_8;
                    if (v7_6 >= 0) {
                        v7_8 = -1;
                    } else {
                        v7_8 = 1;
                    }
                    v3_8 += v7_8;
                }
                cn.metty.avalon.OverlayService.access$2400(this.this$0, v3_8, 1);
            }
        }
        return v1_0;
    }

    public void fling(int p1)
    {
        return;
    }

    void populate(int p6)
    {
        int v0 = 0;
        while (v0 < this.track.getChildCount()) {
            android.widget.FrameLayout v1_4 = ((android.widget.FrameLayout) this.track.getChildAt(v0));
            if (Math.abs((v0 - p6)) <= 1) {
                if (v1_4.getChildCount() == 0) {
                    v1_4.addView(cn.metty.avalon.OverlayService.access$2100(this.this$0, v0, this.pageHeight), new android.widget.FrameLayout$LayoutParams(-1, -1));
                }
            } else {
                if (v1_4.getChildCount() > 0) {
                    v1_4.removeAllViews();
                }
            }
            v0++;
        }
        return;
    }
}
