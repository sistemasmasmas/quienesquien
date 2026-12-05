package com.sistemasmas.quienesquien.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Reemplazo propio de la librería "StyleableToast" (ya no se puede descargar).
 * Mantiene la misma forma de uso:
 *
 * new StyleableToast.Builder(ctx).text("hola").backgroundColor(c).icon(R.drawable.x).build().show();
 */
public class StyleableToast {

    private final Toast toast;

    private StyleableToast(Toast toast) {
        this.toast = toast;
    }

    public void show() {
        toast.show();
    }

    public static class Builder {
        private final Context context;
        private CharSequence text = "";
        private Typeface typeface;
        private int textColor = 0xFFFFFFFF;
        private int backgroundColor = 0xFF555555;
        private int duration = Toast.LENGTH_SHORT;
        private int iconRes = 0;
        private boolean spinIcon = false;
        private boolean bold = false;
        private int alpha = 255;

        public Builder(Context context) { this.context = context; }

        public Builder text(CharSequence t) { this.text = t; return this; }
        public Builder typeface(Typeface t) { this.typeface = t; return this; }
        public Builder textColor(int c) { this.textColor = c; return this; }
        public Builder backgroundColor(int c) { this.backgroundColor = c; return this; }
        public Builder duration(int d) { this.duration = d; return this; }
        public Builder icon(int res) { this.iconRes = res; return this; }
        public Builder spinIcon() { this.spinIcon = true; return this; }
        public Builder textBold() { this.bold = true; return this; }
        public Builder alpha(int a) { this.alpha = a; return this; }

        private int dp(float v) {
            return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                    context.getResources().getDisplayMetrics());
        }

        public StyleableToast build() {
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setGravity(Gravity.CENTER_VERTICAL);
            box.setPadding(dp(18), dp(10), dp(18), dp(10));

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(backgroundColor);
            bg.setCornerRadius(dp(30));
            bg.setAlpha(alpha);
            box.setBackground(bg);

            if (iconRes != 0) {
                ImageView icon = new ImageView(context);
                icon.setImageResource(iconRes);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(28), dp(28));
                lp.rightMargin = dp(10);
                box.addView(icon, lp);
                if (spinIcon) {
                    RotateAnimation spin = new RotateAnimation(0, 360,
                            Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                    spin.setDuration(1000);
                    spin.setRepeatCount(Animation.INFINITE);
                    spin.setInterpolator(new LinearInterpolator());
                    icon.startAnimation(spin);
                }
            }

            TextView tv = new TextView(context);
            tv.setText(text);
            tv.setTextColor(textColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            if (typeface != null) {
                tv.setTypeface(typeface, bold ? Typeface.BOLD : Typeface.NORMAL);
            } else if (bold) {
                tv.setTypeface(Typeface.DEFAULT_BOLD);
            }
            box.addView(tv);

            Toast t = new Toast(context.getApplicationContext());
            t.setDuration(duration);
            setView(t, box);
            return new StyleableToast(t);
        }

        @SuppressWarnings("deprecation")
        private static void setView(Toast t, View v) {
            t.setView(v);
        }
    }
}
