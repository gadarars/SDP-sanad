package com.sanad.model.notification;

import com.sanad.model.user.User;

/**
 * STRATEGY PATTERN (Context): sends through its current NotificationSender, which can be swapped at runtime.
 */
public class Notifier {
    private NotificationSender sender;

    public Notifier(NotificationSender sender) {
        this.sender = sender;
    }

    public void setSender(NotificationSender sender) {
        this.sender = sender;
    }

    public void send(User to, String message) {
        sender.send(to, message);
    }
}
