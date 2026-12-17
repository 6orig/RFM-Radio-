package com.vlad805.fmradio.activity;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.vlad805.fmradio.online.OnlineRadioService;
import com.vlad805.fmradio.online.RadioDirectory;
import com.vlad805.fmradio.online.Stations;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class OnlineRadioActivity extends AppCompatActivity {
    private OnlineRadioService radio;
    private boolean bound;
    private Stations.Station selected = Stations.STARTER.get(0);
    private int surface, onSurface, muted, primary, onPrimary, container, onContainer, secondaryContainer;
    private TextView nowTitle, nowStatus, directoryStatus;
    private MaterialButton play;
    private EditText search;
    private LinearLayout stationList;
    private Spinner filterSpinner;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private int generation;
    private String filter = "ALL";
    private List<Stations.Station> stations = new ArrayList<>();
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            radio = ((OnlineRadioService.LocalBinder) binder).getService();
            if (!radio.getStationUrl().isEmpty()) {
                for (Stations.Station station : stations) {
                    if (station.url.equals(radio.getStationUrl())) { selected = station; break; }
                }
            }
            radio.setListener(OnlineRadioActivity.this::refresh); refresh();
        }
        @Override public void onServiceDisconnected(ComponentName name) { radio = null; refresh(); }
    };
    @Override protected void onCreate(Bundle state) {
        DynamicColors.applyToActivityIfAvailable(this); super.onCreate(state);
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
    private GradientDrawable shape(int color, float radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL)); return t;
    }
    private void space(LinearLayout parent, int height) { parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height))); }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(surface);
        LinearLayout outer = new LinearLayout(this); outer.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL); outer.setOrientation(LinearLayout.VERTICAL); scroll.addView(outer);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(22), dp(30), dp(22), dp(40));
        outer.addView(content, new LinearLayout.LayoutParams(Math.min(getResources().getDisplayMetrics().widthPixels, dp(760)), -2));
        TextView eyebrow = text("الراديو العربي · ARABIC RADIO", 11, primary, true); eyebrow.setLetterSpacing(.06f); content.addView(eyebrow);
        space(content, 10); content.addView(text("Welcome, Ahmed", 34, onSurface, true));
        space(content, 5); content.addView(text("محطات عربية وقرآن من كل مكان", 16, muted, false)); space(content, 24);
        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setPadding(dp(24), dp(24), dp(24), dp(22)); hero.setBackground(shape(container, 30)); content.addView(hero);
        TextView live = text("الاستماع الآن · NOW PLAYING", 11, onContainer, true); hero.addView(live); space(hero, 16);
        nowTitle = text("", 24, onContainer, true); hero.addView(nowTitle); space(hero, 5);
        nowStatus = text("", 14, onContainer, false); hero.addView(nowStatus); space(hero, 18);
        play = new MaterialButton(this); play.setAllCaps(false); play.setTextColor(onPrimary); play.setBackgroundTintList(ColorStateList.valueOf(primary)); play.setCornerRadius(dp(22));
        hero.addView(play, new LinearLayout.LayoutParams(dp(150), dp(52)));
        play.setOnClickListener(v -> { if (radio != null && radio.isActive()) radio.stopPlayback("Playback paused"); else startStation(selected); });
        space(content, 28); content.addView(text("المحطات · Stations", 23, onSurface, true)); space(content, 6);
        content.addView(text("Iraq, Quran and Arabic stations by country", 14, muted, false)); space(content, 12);
        filterSpinner = new Spinner(this);
        List<String> options = new ArrayList<>(); options.add("All Arabic · الكل"); options.add("Quran · القرآن الكريم");
        for (String country : Stations.COUNTRIES) options.add(country);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, options); filterSpinner.setAdapter(adapter);
        filterSpinner.setContentDescription("Choose country or Quran stations"); filterSpinner.setBackground(shape(secondaryContainer, 16));
        content.addView(filterSpinner, new LinearLayout.LayoutParams(-1, dp(52)));
        search = new EditText(this); search.setSingleLine(true); search.setTextSize(16); search.setHint("Search stations · ابحث عن محطة");
        search.setTextColor(onSurface); search.setHintTextColor(muted); search.setPadding(dp(16), 0, dp(16), 0); search.setBackground(shape(secondaryContainer, 16));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(52)); sp.topMargin = dp(10); content.addView(search, sp);
        search.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s,int st,int c,int a) {} public void onTextChanged(CharSequence s,int st,int before,int count) { renderStations(); } public void afterTextChanged(Editable e) {} });
        space(content, 12); directoryStatus = text("", 13, muted, false); content.addView(directoryStatus); space(content, 12);
        stationList = new LinearLayout(this); stationList.setOrientation(LinearLayout.VERTICAL); content.addView(stationList);
        TextView attribution = text("Stations: Radio Browser community directory. Streams may be unavailable or multilingual. HTTPS streams only; internet data charges may apply.", 12, muted, false); content.addView(attribution);
        setContentView(scroll);
        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filter = position == 0 ? "ALL" : position == 1 ? "QURAN" : Stations.CODES[position - 2]; loadStations();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        refresh();
    }
    private boolean matches(Stations.Station s) { return "ALL".equals(filter) || ("QURAN".equals(filter) ? s.quran : filter.equals(s.countryCode)); }
    private void loadStations() {
        int request = ++generation; String current = filter;
        List<Stations.Station> starter = new ArrayList<>(); for (Stations.Station s : Stations.STARTER) if (matches(s)) starter.add(s);
        stations = starter; directoryStatus.setText("Loading directory… · جاري تحميل المحطات"); renderStations();
        executor.execute(() -> {
            try {
                List<Stations.Station> online = RadioDirectory.load(current);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed() || request != generation) return;
                    LinkedHashMap<String, Stations.Station> merged = new LinkedHashMap<>();
                    for (Stations.Station s : starter) merged.put(s.url, s);
                    for (Stations.Station s : online) if (!merged.containsKey(s.url)) merged.put(s.url, s);
                    stations = new ArrayList<>(merged.values());
                    directoryStatus.setText(stations.size() + " stations · Radio Browser"); renderStations();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed() || request != generation) return;
                    directoryStatus.setText("Directory unavailable. Showing " + stations.size() + " saved stations; select the category again to retry."); renderStations();
                });
            }
        });
    }
    private void renderStations() {
        if (stationList == null || search == null) return;
        stationList.removeAllViews(); String query = search.getText().toString().trim().toLowerCase(Locale.ROOT); int count = 0;
        for (Stations.Station s : stations) {
            if (!(s.name + " " + Stations.countryName(s.countryCode)).toLowerCase(Locale.ROOT).contains(query)) continue;
            count++;
            MaterialCardView card = new MaterialCardView(this); card.setRadius(dp(20)); card.setCardElevation(0); card.setStrokeWidth(0); card.setClickable(true); card.setFocusable(true); card.setCardBackgroundColor(secondaryContainer);
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(14), dp(16), dp(14)); card.addView(row);
            TextView badge = text(s.quran ? "۞" : "♫", 20, onContainer, true); badge.setGravity(Gravity.CENTER); badge.setBackground(shape(container, 15)); row.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(48)));
            LinearLayout labels = new LinearLayout(this); labels.setOrientation(LinearLayout.VERTICAL); labels.setPadding(dp(15), 0, dp(6), 0); row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
            labels.addView(text(s.name, 16, onSurface, true)); labels.addView(text(Stations.countryName(s.countryCode) + (s.quran ? " · Quran" : ""), 12, muted, false));
            row.addView(text("›", 28, primary, false)); card.setContentDescription("Play " + s.name + ", " + Stations.countryName(s.countryCode));
            card.setOnClickListener(v -> startStation(s)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(9); stationList.addView(card, p);
        }
        if (count == 0) stationList.addView(text("No stations found. Try another country or search.", 14, muted, false));
    }
    private void startStation(Stations.Station station) {
        selected = station;
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED && !getPreferences(MODE_PRIVATE).getBoolean("notifications_asked", false)) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("notifications_asked", true).apply(); requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }
        Intent intent = new Intent(this, OnlineRadioService.class).setAction(OnlineRadioService.ACTION_PLAY)
                .putExtra(OnlineRadioService.EXTRA_NAME, station.name).putExtra(OnlineRadioService.EXTRA_URL, station.url).putExtra(OnlineRadioService.EXTRA_UUID, station.uuid);
        ContextCompat.startForegroundService(this, intent); nowTitle.setText(station.name); nowStatus.setText("Connecting…");
    }
    private void refresh() {
        if (nowTitle == null) return;
        boolean active = radio != null && radio.isActive();
        nowTitle.setText(active ? radio.getStationName() : selected.name);
        nowStatus.setText(radio == null ? "Choose a station to listen" : radio.getStatus());
        play.setText(active ? "■  Stop" : "▶  Listen");
    }
    @Override protected void onStart() { super.onStart(); bound = bindService(new Intent(this, OnlineRadioService.class), connection, BIND_AUTO_CREATE); }
    @Override protected void onStop() { if (bound) { if (radio != null) radio.setListener(null); unbindService(connection); bound = false; radio = null; } super.onStop(); }
    @Override protected void onDestroy() { generation++; executor.shutdownNow(); super.onDestroy(); }
}
