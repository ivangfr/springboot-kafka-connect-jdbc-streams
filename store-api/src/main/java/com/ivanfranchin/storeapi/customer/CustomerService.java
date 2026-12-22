package com.ivanfranchin.storeapi.customer;

import com.ivanfranchin.storeapi.customer.dto.AddCustomerRequest;
import com.ivanfranchin.storeapi.customer.dto.UpdateCustomerRequest;
import com.ivanfranchin.storeapi.customer.exception.CustomerDeletionException;
import com.ivanfranchin.storeapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.storeapi.customer.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional
    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer addCustomer(AddCustomerRequest addCustomerRequest) {
        return customerRepository.save(Customer.from(addCustomerRequest));
    }

    @Transactional
    public Customer updateCustomer(Long id, UpdateCustomerRequest updateCustomerRequest) {
        Customer customer = validateAndGetCustomerById(id);
        Customer.updateFrom(updateCustomerRequest, customer);
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = validateAndGetCustomerById(id);
        try {
            customerRepository.delete(customer);
        } catch (DataIntegrityViolationException e) {
            throw new CustomerDeletionException(id);
        }
    }

    @Transactional(readOnly = true)
    public Customer validateAndGetCustomerById(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
