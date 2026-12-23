package com.finflow.controller;

import com.finflow.model.Account;
import com.finflow.model.Beneficiary;
import com.finflow.model.Payment;
import com.finflow.model.User;
import com.finflow.security.AuthenticationService;
import com.finflow.security.AuthorizationService;
import com.finflow.service.AccountService;
import com.finflow.service.TransactionService;
import java.math.BigDecimal;

public class PaymentController {
    private final TransactionService transactionService;
    private final AccountService accountService;
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;

    public PaymentController(TransactionService transactionService, AccountService accountService,
                             AuthenticationService authenticationService,
                             AuthorizationService authorizationService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }

    public Payment pay(String userId, String passwordHash, String accountNumber,
                       Beneficiary beneficiary, BigDecimal amount, String method) {
        User user = authenticationService.authenticate(userId, passwordHash);
        Account account = accountService.findAccount(accountNumber);
        if (user == null || account == null || !authorizationService.canAccess(user, account)) {
            return null;
        }
        return transactionService.transfer(account, beneficiary, amount, method);
    }
}
