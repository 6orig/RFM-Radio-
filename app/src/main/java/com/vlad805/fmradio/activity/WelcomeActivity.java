package com.vlad805.fmradio.activity;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.color.DynamicColors;
import com.vlad805.fmradio.view.WelcomeView;

/** A short, non-blocking introduction before the normal startup checks. */
public final class WelcomeActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openApp = this::openApp;
    private WelcomeView welcome;
    private boolean opening;

    @Override
    protected void onCreate(Bundle state) {
        DynamicColors.applyToActivityIfAvailable(this);
        super.onCreate(state);
        // Do not replay the introduction after a configuration change.
        if (state != null || (android.os.Build.VERSION.SDK_INT >= 26
                && !ValueAnimator.areAnimatorsEnabled())) {
            openApp();
            return;
        }
        welcome = new WelcomeView(this);
        setContentView(welcome);

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!opening) handler.postDelayed(openApp, WelcomeView.DURATION_MS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(openApp);
        super.onPause();
    }

    private void openApp() {
        if (opening || isFinishing()) return;
        opening = true;
        startActivity(new Intent(this, OnlineRadioActivity.class));
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("welcome_shown", true);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openApp);
        if (welcome != null) welcome.stopAnimation();
        super.onDestroy();
    }
}
