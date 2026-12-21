package com.sanad.model.notification;

import com.sanad.model.user.User;

/**
 * STRATEGY PATTERN: picks the concrete NotificationSender that can reach a user.
 */
public final class NotificationSenders {

    private NotificationSenders() {
    }

    /** Email when the user has an address, else SMS when they have a phone, else null. */
    public static NotificationSender forUser(User u) {
        return has(u.getEmail()) ? new EmailSender() : has(u.getPhone()) ? new SmsSender() : null;
    }

    private static boolean has(String value) {
        return value != null && !value.isBlank();
    }
}
