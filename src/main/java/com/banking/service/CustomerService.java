package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Customer;

import java.util.List;

/**
 * Service interface for customer-related operations.
 *
 * <p>Placing business logic behind an interface lets tests inject a
 * mock without needing a real database (Dependency Inversion Principle).
 */
public interface CustomerService {

    /**
     * Register a new customer.
     *
     * @param firstName first name
     * @param lastName  last name
     * @param email     must be unique
     * @param phone     contact number
     * @param address   postal address
     * @param rawPin    4–6 digit PIN (will be hashed before storage)
     * @return the created {@link Customer} with its assigned id
     * @throws BankingException if validation fails or the email is already registered
     */
    Customer registerCustomer(String firstName, String lastName, String email,
                              String phone, String address, String rawPin)
            throws BankingException;

    /**
     * Authenticate a customer by email and PIN.
     *
     * @throws AuthenticationException if the credentials are wrong
     * @throws CustomerNotFoundException if no customer has that email
     */
    Customer login(String email, String rawPin)
            throws CustomerNotFoundException, AuthenticationException;

    Customer getCustomerById(int customerId) throws CustomerNotFoundException;

    List<Customer> getAllCustomers();

    Customer updateCustomer(int customerId, String firstName, String lastName,
                            String phone, String address)
            throws CustomerNotFoundException;

    /**
     * Change the PIN for a customer after verifying the old PIN.
     */
    void changePin(int customerId, String oldRawPin, String newRawPin)
            throws CustomerNotFoundException, AuthenticationException, BankingException;
}
