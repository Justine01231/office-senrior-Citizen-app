package com.gov.officeseniors.models;

public class SeniorOption {
    private int id;
    private String name;
    private String displayName;

    public SeniorOption(int id, String firstName, String lastName) {
        this.id = id;
        this.name = firstName + " " + lastName;
        this.displayName = this.name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
