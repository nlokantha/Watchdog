package com.nlokantha.watchdog;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

import androidx.annotation.Nullable;


public class WatchdogService extends Service {

    private static final long CHECK_INTERVAL = 3 * 60 * 1000; // 3 minutes
    private Handler handler;

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundService();
        handler = new Handler();
        handler.post(checkRunnable);
    }

    private final Runnable checkRunnable = new Runnable() {
        @Override
        public void run() {
            WatchdogUtils.checkMainAppOrReboot(WatchdogService.this);
            handler.postDelayed(this, CHECK_INTERVAL);
        }
    };

    private void startForegroundService() {
        String channelId = "watchdog_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Watchdog",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }

        Notification notification = new Notification.Builder(this, channelId)
                .setContentTitle("Watchdog running")
                .setContentText("Monitoring main app")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .build();

        startForeground(1, notification);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
