package com.lloyds.security;

import com.lloyds.dto.CustomerDTO;
import com.lloyds.exception.UserNotFoundException;
import com.lloyds.feign.CustomerInterface;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CustomerDetails implements UserDetailsService
{
    @Autowired
    private CustomerInterface customerFeignClient;

    @Override
    public UserDetails loadUserByUsername(String customerId) throws UserNotFoundException {
        log.info("Attempting to load user by ID: {}", customerId);

        if (customerId == null || customerId.trim().isEmpty()) {
            log.error("Customer ID is null or empty.");
            throw new UserNotFoundException("Customer ID is null or empty.");
        }

        long id;
        try {
            id = Long.parseLong(customerId);
        } catch (NumberFormatException e) {
            log.error("Invalid ID format for customerId: {}", customerId, e);
            throw new UserNotFoundException("Invalid ID format: " + customerId, e);
        }

        log.info("Fetching customer details for ID: {}", id);
        CustomerDTO customer = customerFeignClient.getCustomerById(id).getBody();

        if (customer == null) {
            log.warn("Customer not found with ID: {}", id);
            throw new UserNotFoundException("Customer not found with ID: " + customerId);
        }

        log.info("Customer found for ID: {}. Preparing UserDetails object.", id);
        return org.springframework.security.core.userdetails.User.builder()
                .username(String.valueOf(customer.getId()))
                .password(customer.getPassword())
                .build();
    }
}
