package com.finflow.model;

public class Beneficiary {
    private final User addedBy;
    private final String name;
    private final String destination;

    public Beneficiary(User addedBy, String name, String destination) {
        this.addedBy = addedBy;
        this.name = name;
        this.destination = destination;
    }

    public User getAddedBy() { return addedBy; }
    public String getName() { return name; }
    public String getDestination() { return destination; }
}
