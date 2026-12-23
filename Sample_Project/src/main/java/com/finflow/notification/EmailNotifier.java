package com.finflow.notification;

import com.finflow.model.User;

public class EmailNotifier {
    public void send(User recipient, String message) {
        System.out.println(recipient.getEmail() + " <- " + message);
    }
}
