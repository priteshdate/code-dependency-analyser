package com.finflow.service;

import com.finflow.model.Account;
import com.finflow.model.User;
import com.finflow.repository.AccountRepository;
import com.finflow.utility.AuditLogger;
import java.math.BigDecimal;
import java.util.List;

public class AccountService {
    private final AccountRepository accountRepository;
    private final NotificationService notificationService;
    private final AuditLogger auditLogger;

    public AccountService(AccountRepository accountRepository, NotificationService notificationService,
                          AuditLogger auditLogger) {
        this.accountRepository = accountRepository;
        this.notificationService = notificationService;
        this.auditLogger = auditLogger;
    }

    public Account open(String number, User owner) {
        Account account = new Account(number, owner);
        accountRepository.save(account);
        notificationService.notifyUser(owner.getId(), "Account opened");
        return account;
    }

    public Account findAccount(String number) { return accountRepository.findByNumber(number); }
    public List<Account> findAccounts(User owner) { return accountRepository.findByOwner(owner); }

    public void debit(Account account, BigDecimal amount) {
        account.debit(amount);
        accountRepository.save(account);
        auditLogger.log("DEBIT", account.getNumber());
    }
}
