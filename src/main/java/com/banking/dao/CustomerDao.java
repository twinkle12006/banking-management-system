package com.banking.dao;

import com.banking.model.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Data-Access interface for {@link Customer} entities.
 *
 * <p>Programming to an interface (not an implementation) is a core
 * SOLID principle (Dependency Inversion).  It also makes unit-testing
 * easy: tests inject a mock / stub instead of a real database object.
 */
public interface CustomerDao {

    /** Persist a new customer and return the auto-generated id. */
    int save(Customer customer);

    /** Find by primary key. */
    Optional<Customer> findById(int customerId);

    /** Find by email address (used for login / duplicate check). */
    Optional<Customer> findByEmail(String email);

    /** Return every customer in the system. */
    List<Customer> findAll();

    /** Overwrite mutable customer fields (name, phone, address). */
    boolean update(Customer customer);

    /** Update the stored BCrypt hash for a customer's PIN. */
    boolean updatePinHash(int customerId, String newPinHash);

    /** Hard-delete a customer record. */
    boolean delete(int customerId);
}
