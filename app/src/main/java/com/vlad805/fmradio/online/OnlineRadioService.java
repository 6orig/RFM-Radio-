package com.vlad805.fmradio.online;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

import com.vlad805.fmradio.R;
import com.vlad805.fmradio.activity.OnlineRadioActivity;

import java.io.IOException;

/** Owns the stream independently of the activity, including background playback. */
public final class OnlineRadioService extends Service {
    public static final String ACTION_PLAY = "com.vlad805.fmradio.online.PLAY";
    public static final String ACTION_STOP = "com.vlad805.fmradio.online.STOP";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_URL = "url";
    public static final String EXTRA_UUID = "uuid";
    private static final String CHANNEL = "online_radio";
    private static final int NOTIFICATION_ID = 41;
    private final IBinder binder = new LocalBinder();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable connectionTimeout = () -> stopPlayback("Connection timed out. Try again or choose another station.");
    private MediaPlayer player;
    private AudioManager audioManager;
    private String stationName = "";
    private String stationUrl = "";
    private String status = "Choose a station to listen";
    private boolean active;
    private Runnable listener;
    private final AudioManager.OnAudioFocusChangeListener focusListener = change -> {
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) stopPlayback("Playback paused");
    };

    public final class LocalBinder extends Binder {
        public OnlineRadioService getService() { return OnlineRadioService.this; }
    }
    @Override public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Internet radio playback", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }
    @Override public IBinder onBind(Intent intent) { return binder; }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) { stopSelf(); return START_NOT_STICKY; }
        if (ACTION_STOP.equals(intent.getAction())) {
            stopPlayback("Playback paused");
        } else if (ACTION_PLAY.equals(intent.getAction())) {
            String name = intent.getStringExtra(EXTRA_NAME);
            String url = intent.getStringExtra(EXTRA_URL);
            String uuid = intent.getStringExtra(EXTRA_UUID);
            // A foreground-service launch must post a notification promptly.
            startForeground(NOTIFICATION_ID, notification("Connecting…"));
            play(name, url);
            if (active && uuid != null) new Thread(() -> RadioDirectory.countClick(uuid), "radio-click").start();
        } else stopSelf();
        return START_NOT_STICKY;
    }
    public void setListener(Runnable listener) { this.listener = listener; }
    public String getStationName() { return stationName; }
    public String getStationUrl() { return stationUrl; }
    public String getStatus() { return status; }
    public boolean isActive() { return active; }

    private void changed() { if (listener != null) listener.run(); }
    @SuppressWarnings("deprecation")
    private void play(String name, String url) {
        releasePlayer();
        if (name == null || name.trim().isEmpty() || !RadioDirectory.safeStream(url)) { stopPlayback("Station unavailable"); return; }
        stationName = name;
        stationUrl = url;
        if (audioManager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            stopPlayback("Audio is in use by another app"); return;
        }
        active = true;
        handler.postDelayed(connectionTimeout, 25000);
        status = "Connecting…";
        changed();
        MediaPlayer next = new MediaPlayer();
        player = next;
        try {
            next.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            next.setOnPreparedListener(mp -> {
                if (player != mp) return;
                handler.removeCallbacks(connectionTimeout);
                try { mp.start(); status = "Live · Playing"; updateNotification(); changed(); }
                catch (IllegalStateException e) { stopPlayback("Could not play this stream. Try again."); }
            });
            next.setOnInfoListener((mp, what, extra) -> {
                if (player != mp) return false;
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) status = "Buffering…";
                else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) status = "Live · Playing";
                else return false;
                updateNotification(); changed(); return true;
            });
            next.setOnErrorListener((mp, what, extra) -> {
                if (player == mp) stopPlayback("Stream unavailable. Check your connection or try another station.");
                return true;
            });
            next.setOnCompletionListener(mp -> { if (player == mp) stopPlayback("Stream ended. Tap play to reconnect."); });
            next.setDataSource(url);
            next.prepareAsync();
            updateNotification();
        } catch (IOException | IllegalArgumentException | IllegalStateException | SecurityException e) {
            stopPlayback("Could not connect. Check your connection or try another station.");
        }
    }
    @SuppressWarnings("deprecation")
    public void stopPlayback(String message) {
        active = false;
        handler.removeCallbacks(connectionTimeout);
        releasePlayer();
        if (audioManager != null) audioManager.abandonAudioFocus(focusListener);
        status = message;
        changed();
        stopForeground(true);
        stopSelf();
    }
    private void releasePlayer() {
        handler.removeCallbacks(connectionTimeout);
        MediaPlayer old = player;
        player = null;
        if (old != null) { old.reset(); old.release(); }
    }
    private PendingIntent serviceIntent(String action) {
        Intent intent = new Intent(this, OnlineRadioService.class).setAction(action);
        return PendingIntent.getService(this, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    private Notification notification(String text) {
        Intent open = new Intent(this, OnlineRadioActivity.class);
        PendingIntent content = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_tuner)
                .setContentTitle(stationName.isEmpty() ? getString(R.string.app_name) : stationName)
                .setContentText(text).setContentIntent(content).setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT).setOnlyAlertOnce(true)
                .addAction(android.R.drawable.ic_media_pause, "Stop", serviceIntent(ACTION_STOP))
                .build();
    }
    private void updateNotification() {
        if (active) ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).notify(NOTIFICATION_ID, notification(status));
    }
    @Override public void onDestroy() {
        listener = null;
        releasePlayer();
        if (audioManager != null) audioManager.abandonAudioFocus(focusListener);
        super.onDestroy();
    }
}
