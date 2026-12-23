package com.finflow.security;

import com.finflow.model.User;
import com.finflow.repository.UserRepository;
import com.finflow.utility.AuditLogger;

public class AuthenticationService extends BaseSecurityService {
    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository, AuditLogger auditLogger) {
        super(auditLogger);
        this.userRepository = userRepository;
    }

    public User authenticate(String userId, String passwordHash) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return null;
        }
        boolean allowed = user.getPasswordHash().equals(passwordHash);
        recordDecision(user, allowed);
        return allowed ? user : null;
    }
}
