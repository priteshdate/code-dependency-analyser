package com.finflow.security;

import com.finflow.model.Account;
import com.finflow.model.User;
import com.finflow.utility.AuditLogger;

public class AuthorizationService extends BaseSecurityService {
    public AuthorizationService(AuditLogger auditLogger) {
        super(auditLogger);
    }

    public boolean canAccess(User user, Account account) {
        boolean allowed = account.getOwner().equals(user);
        recordDecision(user, allowed);
        return allowed;
    }
}
