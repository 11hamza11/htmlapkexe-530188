package com.cortex.htmlapkexe5301;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

public class NotifyReceiver extends BroadcastReceiver {
    public static final String CHANNEL_ID = "cx_notify_default_hi_v";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String title = intent.getStringExtra("title");
        String body = intent.getStringExtra("body");
        if (title == null || title.isEmpty()) title = ctx.getString(R.string.app_name);
        if (body == null) body = "";
        showNow(ctx, title, body);
    }

    public static void showNow(Context ctx, String title, String body) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            Uri soundUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int imp = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel ch = new NotificationChannel(CHANNEL_ID, ctx.getString(R.string.app_name), imp);
                ch.enableVibration(true);
                if (soundUri == null) {
                    ch.setSound(null, null);
                } else {
                    AudioAttributes aa = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                    ch.setSound(soundUri, aa);
                }
                nm.createNotificationChannel(ch);
            }
            Intent launch = new Intent(ctx, MainActivity.class);
            launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int pFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
            PendingIntent pi = PendingIntent.getActivity(ctx, 0, launch, pFlags);

            Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(ctx, CHANNEL_ID)
                : new Notification.Builder(ctx);
            b.setContentTitle(title)
             .setContentText(body)
             .setSmallIcon(R.mipmap.ic_launcher)
             .setContentIntent(pi)
             .setAutoCancel(true);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O && soundUri != null) {
                b.setSound(soundUri);
            }
            nm.notify((int) (System.currentTimeMillis() & 0x7FFFFFFF), b.build());
        } catch (Throwable ignored) {}
    }
}
