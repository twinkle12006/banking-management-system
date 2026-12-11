package com.banking.model;

import java.time.LocalDateTime;

/**
 * Represents a bank customer.
 *
 * <p>Demonstrates encapsulation: all fields are private; access is
 * only through getters and setters, allowing validation to be added
 * without breaking callers.
 */
public class Customer {

    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String pinHash;          // BCrypt hash — never the raw PIN
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public Customer() {}

    /** Constructor used when creating a brand-new customer (no DB id yet). */
    public Customer(String firstName, String lastName, String email,
                    String phone, String address, String pinHash) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.phone     = phone;
        this.address   = address;
        this.pinHash   = pinHash;
    }

    /** Full constructor used when loading from the database. */
    public Customer(int customerId, String firstName, String lastName,
                    String email, String phone, String address,
                    String pinHash, LocalDateTime createdAt) {
        this.customerId = customerId;
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.phone      = phone;
        this.address    = address;
        this.pinHash    = pinHash;
        this.createdAt  = createdAt;
    }

    // ----------------------------------------------------------------
    // Getters and setters
    // ----------------------------------------------------------------

    public int getCustomerId()           { return customerId; }
    public void setCustomerId(int id)    { this.customerId = id; }

    public String getFirstName()         { return firstName; }
    public void setFirstName(String v)   { this.firstName = v; }

    public String getLastName()          { return lastName; }
    public void setLastName(String v)    { this.lastName = v; }

    public String getFullName()          { return firstName + " " + lastName; }

    public String getEmail()             { return email; }
    public void setEmail(String v)       { this.email = v; }

    public String getPhone()             { return phone; }
    public void setPhone(String v)       { this.phone = v; }

    public String getAddress()           { return address; }
    public void setAddress(String v)     { this.address = v; }

    public String getPinHash()           { return pinHash; }
    public void setPinHash(String v)     { this.pinHash = v; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime v)    { this.createdAt = v; }

    @Override
    public String toString() {
        return String.format("Customer{id=%d, name='%s', email='%s', phone='%s'}",
                customerId, getFullName(), email, phone);
    }
}
