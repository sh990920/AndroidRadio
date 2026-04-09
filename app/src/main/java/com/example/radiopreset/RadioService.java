package com.example.radiopreset;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;

public class RadioService extends Service {

    public static final String ACTION_PLAY = "com.example.radiopreset.action.PLAY";
    public static final String ACTION_STOP = "com.example.radiopreset.action.STOP";
    public static final String EXTRA_STATION_ID = "station_id";

    private static final String TAG = "RadioDebug";
    private static final String CHANNEL_ID = "radio_preset_channel";
    private static final int NOTI_ID = 1001;

    private ExoPlayer player;
    private final StreamUrlResolver resolver = new StreamUrlResolver();

    @Override
    public void onCreate() {
        super.onCreate();

        player = new ExoPlayer.Builder(this).build();

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build();

        player.setAudioAttributes(attrs, true);
        player.setHandleAudioBecomingNoisy(true);

        ensureNotificationChannel();
        startForeground(NOTI_ID, buildNotification("준비 중"));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        Log.e(TAG, "onStartCommand action=" + action);

        if (ACTION_STOP.equals(action)) {
            stopPlaybackAndSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_PLAY.equals(action)) {
            String stationId = intent.getStringExtra(EXTRA_STATION_ID);
            RadioStation station = StationRepository.get(stationId);

            if (station == null) {
                Log.e(TAG, "station not found: " + stationId);
                updateNotification("채널 없음");
                return START_STICKY;
            }

            updateNotification("불러오는 중: " + station.name);
            resolveAndPlay(station);
            return START_STICKY;
        }

        return START_STICKY;
    }

    private void resolveAndPlay(RadioStation station) {
        new Thread(() -> {
            try {
                String realUrl = resolver.resolve(station);
                Log.e(TAG, "resolved url=" + realUrl);
                runOnMainThread(() -> playResolvedUrl(station.name, realUrl));
            } catch (Exception e) {
                Log.e(TAG, "resolve failed: " + station.name, e);
                runOnMainThread(() -> updateNotification("실패: " + station.name));
            }
        }).start();
    }

    private void playResolvedUrl(String stationName, String url) {
        try {
            updateNotification("재생 중: " + stationName);

            Uri uri = Uri.parse(url);

            DefaultHttpDataSource.Factory httpFactory = new DefaultHttpDataSource.Factory()
                    .setUserAgent("RadioPreset/1.0")
                    .setAllowCrossProtocolRedirects(true); // :contentReference[oaicite:10]{index=10}

            DataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this, httpFactory);

            MediaItem item = new MediaItem.Builder().setUri(uri).build();

            MediaSource mediaSource;
            if (url.contains(".m3u8")) {
                mediaSource = new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(item);
            } else {
                mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(item);
            }

            player.setMediaSource(mediaSource);
            player.prepare();
            player.play();

        } catch (Exception e) {
            Log.e(TAG, "playResolvedUrl failed", e);
            updateNotification("재생 실패: " + stationName);
        }
    }

    private void runOnMainThread(Runnable r) {
        android.os.Handler h = new android.os.Handler(getMainLooper());
        h.post(r);
    }

    private void stopPlaybackAndSelf() {
        try {
            if (player != null) {
                player.stop();
            }
        } catch (Exception ignored) {}
        stopForeground(true);
        stopSelf();
    }

    private void ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "RadioPreset Playback",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification(String text) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("RadioPreset")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NOTI_ID, buildNotification(text));
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        try {
            if (player != null) player.release();
        } catch (Exception ignored) {}
        super.onDestroy();
    }
}
