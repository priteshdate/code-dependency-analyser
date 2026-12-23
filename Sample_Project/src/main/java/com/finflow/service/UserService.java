package com.finflow.service;

import com.finflow.model.Account;
import com.finflow.model.User;
import com.finflow.repository.UserRepository;
import com.finflow.utility.AuditLogger;
import java.util.List;

public class UserService {
    private final UserRepository userRepository;
    private final AuditLogger auditLogger;
    private AccountService accountService;

    public UserService(UserRepository userRepository, AuditLogger auditLogger) {
        this.userRepository = userRepository;
        this.auditLogger = auditLogger;
    }

    public void setAccountService(AccountService accountService) {
        this.accountService = accountService;
    }

    public User register(User user) {
        userRepository.save(user);
        auditLogger.log("REGISTER", user.getId());
        return user;
    }

    public User findUser(String id) { return userRepository.findById(id); }

    public List<Account> accountsOf(User user) {
        return accountService.findAccounts(user);
    }
}
