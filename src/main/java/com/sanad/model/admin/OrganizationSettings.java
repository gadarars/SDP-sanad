package com.sanad.model.admin;

/**
 * MODEL: the organization's own details, printed on its documents.
 */
public class OrganizationSettings {
    private final String name;
    private final String address;
    private final String taxNumber;

    public OrganizationSettings(String name, String address, String taxNumber) {
        this.name = name;
        this.address = address;
        this.taxNumber = taxNumber;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getTaxNumber() {
        return taxNumber;
    }
}
