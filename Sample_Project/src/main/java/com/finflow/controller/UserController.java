package com.finflow.controller;

import com.finflow.model.Account;
import com.finflow.model.User;
import com.finflow.security.AuthenticationService;
import com.finflow.service.UserService;
import java.util.Collections;
import java.util.List;

public class UserController {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    public UserController(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    public User register(User user) { return userService.register(user); }

    public List<Account> listAccounts(String userId, String passwordHash) {
        User user = authenticationService.authenticate(userId, passwordHash);
        return user == null ? Collections.emptyList() : userService.accountsOf(user);
    }
}
