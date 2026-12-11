package com.banking.service;

import com.banking.dao.CustomerDao;
import com.banking.exception.*;
import com.banking.model.Customer;
import com.banking.util.InputValidator;
import com.banking.util.PasswordUtil;

import java.util.List;

/**
 * Business-logic implementation of {@link CustomerService}.
 *
 * <p>This class depends on the {@link CustomerDao} interface, not the
 * concrete implementation, satisfying the Dependency Inversion Principle.
 */
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDao customerDao;

    public CustomerServiceImpl(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    // ----------------------------------------------------------------
    // registerCustomer
    // ----------------------------------------------------------------

    @Override
    public Customer registerCustomer(String firstName, String lastName,
                                     String email, String phone,
                                     String address, String rawPin)
            throws BankingException {

        // --- Validation ---
        if (InputValidator.isBlank(firstName) || InputValidator.isBlank(lastName)) {
            throw new BankingException("First name and last name are required.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new BankingException("Invalid email address: " + email);
        }
        if (!InputValidator.isValidPhone(phone)) {
            throw new BankingException("Invalid phone number: " + phone);
        }
        if (!InputValidator.isValidPin(rawPin)) {
            throw new BankingException(
                    "PIN must be 4–6 digits and contain only numbers.");
        }

        // --- Duplicate check ---
        if (customerDao.findByEmail(email.trim().toLowerCase()).isPresent()) {
            throw new BankingException(
                    "A customer with email '" + email + "' already exists.");
        }

        // --- Persist ---
        String pinHash = PasswordUtil.hash(rawPin);
        Customer customer = new Customer(firstName.trim(), lastName.trim(),
                email.trim().toLowerCase(), phone.trim(), address.trim(), pinHash);
        customerDao.save(customer);
        return customer;
    }

    // ----------------------------------------------------------------
    // login
    // ----------------------------------------------------------------

    @Override
    public Customer login(String email, String rawPin)
            throws CustomerNotFoundException, AuthenticationException {

        Customer customer = customerDao.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new CustomerNotFoundException(email));

        if (!PasswordUtil.verify(rawPin, customer.getPinHash())) {
            throw new AuthenticationException();
        }
        return customer;
    }

    // ----------------------------------------------------------------
    // getCustomerById
    // ----------------------------------------------------------------

    @Override
    public Customer getCustomerById(int customerId) throws CustomerNotFoundException {
        return customerDao.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(String.valueOf(customerId)));
    }

    // ----------------------------------------------------------------
    // getAllCustomers
    // ----------------------------------------------------------------

    @Override
    public List<Customer> getAllCustomers() {
        return customerDao.findAll();
    }

    // ----------------------------------------------------------------
    // updateCustomer
    // ----------------------------------------------------------------

    @Override
    public Customer updateCustomer(int customerId, String firstName, String lastName,
                                   String phone, String address)
            throws CustomerNotFoundException {

        Customer customer = getCustomerById(customerId);

        if (!InputValidator.isBlank(firstName))  customer.setFirstName(firstName.trim());
        if (!InputValidator.isBlank(lastName))   customer.setLastName(lastName.trim());
        if (!InputValidator.isBlank(phone))      customer.setPhone(phone.trim());
        if (!InputValidator.isBlank(address))    customer.setAddress(address.trim());

        customerDao.update(customer);
        return customer;
    }

    // ----------------------------------------------------------------
    // changePin
    // ----------------------------------------------------------------

    @Override
    public void changePin(int customerId, String oldRawPin, String newRawPin)
            throws CustomerNotFoundException, AuthenticationException, BankingException {

        Customer customer = getCustomerById(customerId);

        if (!PasswordUtil.verify(oldRawPin, customer.getPinHash())) {
            throw new AuthenticationException("Current PIN is incorrect.");
        }
        if (!InputValidator.isValidPin(newRawPin)) {
            throw new BankingException("New PIN must be 4–6 digits.");
        }

        customer.setPinHash(PasswordUtil.hash(newRawPin));
        customerDao.updatePinHash(customer.getCustomerId(), customer.getPinHash());
    }
}
