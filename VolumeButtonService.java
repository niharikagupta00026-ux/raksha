package com.rakshanet.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;

public class VolumeButtonService extends Service {
    private static final String CHANNEL_ID = "RakshaNetChannel";
    private AudioManager audioManager;
    private int pressCount = 0;
    private long lastPressTime = 0;
    private int lastVolume = 0;

    private BroadcastReceiver volumeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("android.media.VOLUME_CHANGED_ACTION")) {
                int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                
                if (currentVolume != lastVolume) {
                    handleVolumePress();
                    lastVolume = currentVolume;
                }
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        lastVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.media.VOLUME_CHANGED_ACTION");
        registerReceiver(volumeReceiver, filter);
        
        startForeground(1, createNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    private void handleVolumePress() {
        long currentTime = System.currentTimeMillis();
        
        if (currentTime - lastPressTime > 2000) {
            pressCount = 0;
        }
        
        pressCount++;
        lastPressTime = currentTime;
        
        android.util.Log.d("RakshaNet", "Volume pressed: " + pressCount);
        
        if (pressCount >= 3) {
            android.util.Log.d("RakshaNet", "🚨 SOS TRIGGERED!");
            SosModule.triggerSOS();
            pressCount = 0;
        }
    }

    private Notification createNotification() {
        createNotificationChannel();
        
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Raksha Net Active")
                .setContentText("Volume shortcut enabled")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Raksha Net Service",
                NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(volumeReceiver);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}