package com.finflow.service;

import com.finflow.model.User;
import com.finflow.notification.EmailNotifier;
import com.finflow.utility.AuditLogger;

public class NotificationService {
    private final UserService userService;
    private final EmailNotifier emailNotifier;
    private final AuditLogger auditLogger;

    public NotificationService(UserService userService, EmailNotifier emailNotifier, AuditLogger auditLogger) {
        this.userService = userService;
        this.emailNotifier = emailNotifier;
        this.auditLogger = auditLogger;
    }

    public void notifyUser(String userId, String message) {
        User user = userService.findUser(userId);
        if (user != null) {
            emailNotifier.send(user, message);
            auditLogger.log("NOTIFY", userId);
        }
    }
}
