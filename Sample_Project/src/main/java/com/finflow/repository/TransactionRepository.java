package com.finflow.repository;

import com.finflow.model.Account;
import com.finflow.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final List<Transaction> transactions = new ArrayList<>();

    public void save(Transaction transaction) { transactions.add(transaction); }

    public List<Transaction> findByAccount(Account account) {
        List<Transaction> matches = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction.getSource().equals(account)) {
                matches.add(transaction);
            }
        }
        return matches;
    }
}
