package com.finflow.controller;

import com.finflow.model.Account;
import com.finflow.model.Transaction;
import com.finflow.model.User;
import com.finflow.security.AuthenticationService;
import com.finflow.security.AuthorizationService;
import com.finflow.service.AccountService;
import com.finflow.service.TransactionService;
import java.util.Collections;
import java.util.List;

public class TransactionController {
    private final TransactionService transactionService;
    private final AccountService accountService;
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;

    public TransactionController(TransactionService transactionService, AccountService accountService,
                                 AuthenticationService authenticationService,
                                 AuthorizationService authorizationService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }

    public List<Transaction> history(String userId, String passwordHash, String accountNumber) {
        User user = authenticationService.authenticate(userId, passwordHash);
        Account account = accountService.findAccount(accountNumber);
        if (user == null || account == null || !authorizationService.canAccess(user, account)) {
            return Collections.emptyList();
        }
        return transactionService.history(account);
    }
}
