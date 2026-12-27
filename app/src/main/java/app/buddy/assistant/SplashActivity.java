package app.buddy.assistant;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Animated launch / loading screen for Soul Mobile.
 * Plays a gentle aurora orb pulse and smoothly enters the app (Onboarding on first run,
 * otherwise the Chats home screen) without delaying deep-links or shortcuts.
 */
public class SplashActivity extends Activity {
    private static final long SPLASH_MS = 1150L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ValueAnimator ringAnim;
    private boolean navigated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Theme.load(this);
        Window w = getWindow();
        w.setStatusBarColor(0xFF0B0D14);
        w.setNavigationBarColor(0xFF0B0D14);

        // Pass through launcher shortcuts / deep links straight to MainActivity.
        Intent incoming = getIntent();
        if (incoming != null && (incoming.getBooleanExtra("newChat", false)
                || incoming.getBooleanExtra("askMic", false)
                || incoming.getBooleanExtra("update", false))) {
            goMain();
            return;
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0B0D14);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout orbStack = new FrameLayout(this);
        int stackSize = Ui.dp(this, 210);

        final View halo = new View(this);
        GradientDrawable ringBg = new GradientDrawable();
        ringBg.setShape(GradientDrawable.OVAL);
        ringBg.setColor(0x167C6CF6);
        ringBg.setStroke(Ui.dp(this, 2), 0xAA38BDF8);
        halo.setBackground(ringBg);
        FrameLayout.LayoutParams haloLp = new FrameLayout.LayoutParams(
                Ui.dp(this, 186), Ui.dp(this, 186), Gravity.CENTER);
        orbStack.addView(halo, haloLp);

        ImageView orb = new ImageView(this);
        orb.setImageResource(R.drawable.soul_onboarding);
        orb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        orb.setClipToOutline(true);
        orb.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View v, android.graphics.Outline o) {
                o.setOval(0, 0, v.getWidth(), v.getHeight());
            }
        });
        FrameLayout.LayoutParams orbLp = new FrameLayout.LayoutParams(
                Ui.dp(this, 162), Ui.dp(this, 162), Gravity.CENTER);
        orbStack.addView(orb, orbLp);

        center.addView(orbStack, new LinearLayout.LayoutParams(stackSize, stackSize));

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(32);
        title.setTextColor(Color.parseColor("#F5F7FF"));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(-0.02f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = Ui.dp(this, 18);
        center.addView(title, titleLp);

        TextView sub = new TextView(this);
        sub.setText(Prefs.onboarded(this) ? "Starting your AI assistant…" : "Preparing setup guide…");
        sub.setTextSize(14);
        sub.setTextColor(Color.parseColor("#A2ACC6"));
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Ui.dp(this, 8);
        center.addView(sub, subLp);

        FrameLayout.LayoutParams centerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(center, centerLp);
        setContentView(root);

        // Smooth entrance + breathing glow
        center.setAlpha(0f);
        center.animate().alpha(1f).setDuration(420L).start();

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(orb, View.SCALE_X, 0.94f, 1.03f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(orb, View.SCALE_Y, 0.94f, 1.03f);
        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(scaleX, scaleY);
        pulse.setDuration(900L);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();

        ringAnim = ValueAnimator.ofFloat(0.92f, 1.10f);
        ringAnim.setDuration(1100L);
        ringAnim.setRepeatMode(ValueAnimator.REVERSE);
        ringAnim.setRepeatCount(ValueAnimator.INFINITE);
        ringAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        ringAnim.addUpdateListener(a -> {
            float s = (float) a.getAnimatedValue();
            halo.setScaleX(s);
            halo.setScaleY(s);
            halo.setAlpha(1.18f - s * 0.6f);
        });
        ringAnim.start();

        handler.postDelayed(this::goMain, SPLASH_MS);
    }

    private void goMain() {
        if (navigated || isFinishing()) return;
        navigated = true;
        Intent next = new Intent(this, MainActivity.class);
        if (getIntent() != null) {
            if (getIntent().getAction() != null) next.setAction(getIntent().getAction());
            if (getIntent().getExtras() != null) next.putExtras(getIntent().getExtras());
        }
        startActivity(next);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (ringAnim != null) ringAnim.cancel();
        super.onDestroy();
    }
}
