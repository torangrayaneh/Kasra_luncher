package com.kasra.launcher;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
public class KasraNotificationListener extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification sbn) { }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) { }
}
