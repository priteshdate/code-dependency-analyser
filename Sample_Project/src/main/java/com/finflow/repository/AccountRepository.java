package com.finflow.repository;

import com.finflow.model.Account;
import com.finflow.model.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AccountRepository {
    private final Map<String, Account> accounts = new HashMap<>();

    public void save(Account account) { accounts.put(account.getNumber(), account); }
    public Account findByNumber(String number) { return accounts.get(number); }

    public List<Account> findByOwner(User owner) {
        return accounts.values().stream()
                .filter(account -> account.getOwner().equals(owner))
                .collect(Collectors.toList());
    }
}
