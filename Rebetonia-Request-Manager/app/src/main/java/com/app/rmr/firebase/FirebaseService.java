package com.app.rmr.firebase;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.app.rmr.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

/**
 * Service to handle Firebase Cloud Messaging (FCM) notifications.
 * Manages token updates and processes incoming messages to display local notifications.
 */
public class FirebaseService extends FirebaseMessagingService {
    private NotificationManager mNotificationManager;

    /**
     * Called when a new FCM token is generated.
     * @param token The new registration token.
     */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                "requests", getString(R.string.requests), NotificationManager.IMPORTANCE_HIGH
        );
        mNotificationManager = getSystemService(NotificationManager.class);
        mNotificationManager.createNotificationChannel(channel);
        Log.d("FCM", "FirebaseService created!");
    }

    /**
     * Called when a message is received from FCM.
     * Extracts data from the message and displays a high-priority notification.
     * @param message The received RemoteMessage.
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onMessageReceived(RemoteMessage message) {
        if (!message.getData().isEmpty()) {
            String title = message.getData().get("title");
            String body = message.getData().get("body");

            Intent openIntent = new Intent(getApplicationContext(), com.app.rmr.MainActivity.class)
                    .setAction("highlight")
                    .putExtra("highlight", true);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    getApplicationContext(),
                    2,
                    openIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );

            Notification requestNotification = new Notification.Builder(getApplicationContext(), "requests")
                    .setContentTitle(title)
                    .setContentText(body)
                    .setContentIntent(pendingIntent)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setAutoCancel(true)
                    .build();

            mNotificationManager.notify(1, requestNotification);
        }
    }
}
