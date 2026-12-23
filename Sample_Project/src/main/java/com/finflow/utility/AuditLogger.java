package com.finflow.utility;

import java.util.ArrayList;
import java.util.List;

public class AuditLogger {
    private final List<String> entries = new ArrayList<>();

    public void log(String action, String reference) {
        entries.add(action + ":" + reference);
    }

    public List<String> getEntries() { return new ArrayList<>(entries); }
}
