package com.vlad805.fmradio.activity;

import android.Manifest;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.vlad805.fmradio.online.OnlineRadioService;
import com.vlad805.fmradio.online.Stations;

/** Internet-radio home, sized for both phones and larger screens. */
public final class OnlineRadioActivity extends AppCompatActivity {
    private OnlineRadioService radio;
    private boolean bound;
    private int chosen;
    private int surface, onSurface, muted, primary, onPrimary, container, onContainer, secondaryContainer;
    private TextView nowTitle, nowStatus, playHint;
    private MaterialButton play;
    private final MaterialCardView[] stationCards = new MaterialCardView[Stations.NAMES.length];
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            radio = ((OnlineRadioService.LocalBinder) binder).getService();
            if (radio.getStation() >= 0) chosen = radio.getStation();
            radio.setListener(OnlineRadioActivity.this::refresh);
            refresh();
        }
        @Override public void onServiceDisconnected(ComponentName name) { radio = null; refresh(); }
    };

    @Override protected void onCreate(Bundle state) {
        DynamicColors.applyToActivityIfAvailable(this);
        super.onCreate(state);
        if (state != null) chosen = state.getInt("station", 0);
        surface = color(com.google.android.material.R.attr.colorSurface);
        onSurface = color(com.google.android.material.R.attr.colorOnSurface);
        muted = color(com.google.android.material.R.attr.colorOnSurfaceVariant);
        primary = color(androidx.appcompat.R.attr.colorPrimary);
        onPrimary = color(com.google.android.material.R.attr.colorOnPrimary);
        container = color(com.google.android.material.R.attr.colorPrimaryContainer);
        onContainer = color(com.google.android.material.R.attr.colorOnPrimaryContainer);
        secondaryContainer = color(com.google.android.material.R.attr.colorSecondaryContainer);
        buildUi();
    }
    private int color(int attr) { return MaterialColors.getColor(this, attr, 0xff555555); }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, float radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL)); return t;
    }
    private void addSpace(LinearLayout parent, int height) { View v = new View(this); parent.addView(v, new LinearLayout.LayoutParams(1, dp(height))); }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(surface);
        LinearLayout outer = new LinearLayout(this); outer.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL); outer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(outer);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(30), dp(22), dp(40));
        int width = Math.min(getResources().getDisplayMetrics().widthPixels, dp(760));
        outer.addView(content, new LinearLayout.LayoutParams(width, -2));
        TextView eyebrow = text("YOUR SOUND, EVERYWHERE", 11, primary, true); eyebrow.setLetterSpacing(.12f); content.addView(eyebrow);
        addSpace(content, 10);
        content.addView(text("Welcome, Ahmed", 34, onSurface, true));
        addSpace(content, 5);
        content.addView(text("Discover something good to listen to.", 15, muted, false));
        addSpace(content, 26);

        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setPadding(dp(24), dp(24), dp(24), dp(22)); hero.setBackground(shape(container, 30));
        content.addView(hero, new LinearLayout.LayoutParams(-1, -2));
        TextView live = text("INTERNET RADIO", 11, onContainer, true); live.setLetterSpacing(.14f); hero.addView(live);
        addSpace(hero, 22);
        nowTitle = text("", 27, onContainer, true); hero.addView(nowTitle);
        addSpace(hero, 5);
        nowStatus = text("", 14, onContainer, false); hero.addView(nowStatus);
        addSpace(hero, 22);
        LinearLayout controls = new LinearLayout(this); controls.setGravity(Gravity.CENTER_VERTICAL); hero.addView(controls);
        play = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonStyle);
        play.setAllCaps(false); play.setTextColor(onPrimary); play.setBackgroundTintList(ColorStateList.valueOf(primary));
        play.setCornerRadius(dp(22)); play.setMinHeight(dp(52));
        controls.addView(play, new LinearLayout.LayoutParams(dp(128), dp(52)));
        play.setOnClickListener(v -> {
            if (radio != null && radio.isActive() && radio.getStation() == chosen) radio.stopPlayback("Playback paused");
            else startStation(chosen);
        });
        playHint = text("  STREAMING ONLINE", 10, onContainer, true); playHint.setLetterSpacing(.08f); controls.addView(playHint);
        addSpace(content, 30);
        content.addView(text("Find your station", 23, onSurface, true));
        addSpace(content, 5);
        content.addView(text("A little something for every mood.", 14, muted, false));
        addSpace(content, 16);
        for (int i = 0; i < Stations.NAMES.length; i++) {
            final int index = i;
            MaterialCardView card = new MaterialCardView(this); stationCards[i] = card;
            card.setRadius(dp(22)); card.setCardElevation(0); card.setStrokeWidth(0); card.setClickable(true); card.setFocusable(true);
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(15), dp(16), dp(15)); card.addView(row);
            TextView badge = text(String.format(java.util.Locale.ROOT, "%02d", i + 1), 14, onContainer, true);
            badge.setGravity(Gravity.CENTER); badge.setBackground(shape(container, 15));
            row.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(48)));
            LinearLayout labels = new LinearLayout(this); labels.setOrientation(LinearLayout.VERTICAL); labels.setPadding(dp(15), 0, dp(6), 0);
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
            labels.addView(text(Stations.NAMES[i], 17, onSurface, true));
            labels.addView(text(Stations.DESCRIPTIONS[i], 13, muted, false));
            TextView arrow = text("›", 28, primary, false); arrow.setContentDescription("Play " + Stations.NAMES[i]); row.addView(arrow);
            card.setContentDescription("Play " + Stations.NAMES[i] + ", " + Stations.DESCRIPTIONS[i]);
            card.setOnClickListener(v -> { chosen = index; startStation(index); });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2); params.bottomMargin = dp(9); content.addView(card, params);
        }
        addSpace(content, 12);
        content.addView(text("Streams are provided by their broadcasters and use mobile data when you're not on Wi-Fi.", 12, muted, false));
        setContentView(scroll);
        refresh();
    }
    private void startStation(int index) {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && !getPreferences(MODE_PRIVATE).getBoolean("notifications_asked", false)) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("notifications_asked", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }
        chosen = index;
        Intent intent = new Intent(this, OnlineRadioService.class).setAction(OnlineRadioService.ACTION_PLAY)
                .putExtra(OnlineRadioService.EXTRA_STATION, index);
        ContextCompat.startForegroundService(this, intent);
        refresh();
    }
    private void refresh() {
        if (nowTitle == null) return;
        boolean active = radio != null && radio.isActive();
        if (active && radio.getStation() >= 0) chosen = radio.getStation();
        nowTitle.setText(Stations.NAMES[chosen]);
        nowStatus.setText(radio == null ? "Choose a station to listen" : radio.getStatus());
        play.setText(active ? "■  Stop" : "▶  Listen");
        for (int i = 0; i < stationCards.length; i++) if (stationCards[i] != null) stationCards[i].setCardBackgroundColor(i == chosen ? container : secondaryContainer);
    }
    @Override protected void onStart() { super.onStart(); bound = bindService(new Intent(this, OnlineRadioService.class), connection, BIND_AUTO_CREATE); }
    @Override protected void onStop() {
        if (bound) { if (radio != null) radio.setListener(null); unbindService(connection); bound = false; radio = null; }
        super.onStop();
    }
    @Override protected void onSaveInstanceState(Bundle out) { out.putInt("station", chosen); super.onSaveInstanceState(out); }
}
