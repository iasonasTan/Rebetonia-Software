package com.app.rmr;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class FirebaseService extends FirebaseMessagingService {
    private NotificationManager mNotificationManager;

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
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onMessageReceived(RemoteMessage message) {
        // Ελέγχουμε αν το μήνυμα περιέχει δεδομένα (data payload)
        if (!message.getData().isEmpty()) {
            String title = message.getData().get("title");
            String body = message.getData().get("body");

            Intent openIntent = new Intent(getApplicationContext(), MainActivity.class)
                    .setAction("highlight")
                    .putExtra("highlight", true);

            // Μικρό tip: Πρόσθεσε το FLAG_UPDATE_CURRENT για να είσαι σίγουρος ότι τα extras δεν θα χαθούν αν υπάρξει κι άλλη ειδοποίηση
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
                    .setSmallIcon(R.mipmap.ic_launcher) // Βεβαιώσου ότι έχεις ένα λευκό/διάφανο εικονίδιο για το smallIcon
                    .setAutoCancel(true)
                    .build();

            mNotificationManager.notify(1, requestNotification);
        }
    }

//    @RequiresApi(api = Build.VERSION_CODES.O)
//    @Override
//    public void onMessageReceived(RemoteMessage message) {
//        RemoteMessage.Notification notification = message.getNotification();
//        if(notification != null) {
//            String title = notification.getTitle();
//            String body = notification.getBody();
//
//            Intent openIntent = new Intent(getApplicationContext(), MainActivity.class)
//                    .setAction("highlight")
//                    .putExtra("highlight", true);
//            PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 2, openIntent, PendingIntent.FLAG_IMMUTABLE);
//
//            Notification requestNotification = new Notification.Builder(getApplicationContext(), "requests")
//                    .setContentTitle(title)
//                    .setContentText(body)
//                    .setContentIntent(pendingIntent)
//                    .setSmallIcon(R.mipmap.ic_launcher)
//                    .setAutoCancel(true)
//                    .build();
//
//            mNotificationManager.notify(1, requestNotification);
//        }
//    }
}
