package com.finflow.security;

import com.finflow.model.User;
import com.finflow.utility.AuditLogger;

public abstract class BaseSecurityService {
    protected final AuditLogger auditLogger;

    protected BaseSecurityService(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    protected void recordDecision(User user, boolean allowed) {
        auditLogger.log(allowed ? "ALLOWED" : "DENIED", user.getId());
    }
}
