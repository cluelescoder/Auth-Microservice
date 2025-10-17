package com.lloyds.service.impl;

import com.lloyds.dto.CustomerDTO;
import com.lloyds.exception.CustomException;
import com.lloyds.exception.UserNotFoundException;
import com.lloyds.feign.CustomerInterface;
import com.lloyds.security.JwtUtil;
import com.lloyds.service.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LoginServiceImpl implements LoginService {

    private static final Logger logger = LoggerFactory.getLogger(LoginServiceImpl.class);

    private final CustomerInterface customerFeignClient;
    private final JwtUtil jwtUtil;
    private static final String CUSTOMER_NOT_FOUND_LOG = "Customer not found for ID: {}";
    private static final String CUSTOMER_NOT_FOUND_ID = "Customer not found for ID: ";

    public LoginServiceImpl(CustomerInterface customerFeignClient, JwtUtil jwtUtil) {
        this.customerFeignClient = customerFeignClient;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public ResponseEntity<CustomerDTO> getCustomerById(Long id) {
        logger.info("Fetching customer details for ID: {}", id);
        ResponseEntity<CustomerDTO> response = customerFeignClient.getCustomerById(id);

        if (response == null || response.getStatusCode() == HttpStatus.NOT_FOUND || response.getBody() == null) {
            logger.warn(CUSTOMER_NOT_FOUND_LOG, id);
            throw new UserNotFoundException(CUSTOMER_NOT_FOUND_ID + id);
        }

        logger.info("Successfully fetched customer details for ID: {}", id);
        return response;
    }

    @Override
    public String getCustomerFullName(Long id) {
        logger.info("Fetching full name for customer ID: {}", id);
        ResponseEntity<CustomerDTO> response = getCustomerById(id);

        CustomerDTO customer = response.getBody();

        if (customer.getFirstName() == null || customer.getFirstName().isEmpty()) {
            logger.error("Customer's first name is null or empty for ID: {}", id);
            throw new CustomException("Customer's first name is null or empty for ID: " + id);
        }

        if (customer.getLastName() == null || customer.getLastName().isEmpty()) {
            logger.error("Customer's last name is null or empty for ID: {}", id);
            throw new CustomException("Customer's last name is null or empty for ID: " + id);
        }

        String firstName = customer.getFirstName();
        String middleName = customer.getMiddleName();
        String lastName = customer.getLastName();

        String fullName = (middleName == null || middleName.isEmpty())
                ? String.format("%s %s", firstName, lastName)
                : String.format("%s %s %s", firstName, middleName, lastName);

        logger.info("Full name for customer ID {}: {}", id, fullName);
        return fullName.trim();
    }

    @Override
    public Map<String, Object> login(Long id, String password) {
        logger.info("Attempting login for customer ID: {}", id);

        ResponseEntity<CustomerDTO> response = getCustomerById(id);

        CustomerDTO customer = response.getBody();

        if (customer.getPassword() == null || !password.equals(customer.getPassword())) {
            logger.warn("Invalid credentials for ID: {}", id);
            throw new CustomException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(customer.getId().intValue());

        Map<String, String> userDetails = new HashMap<>();
        userDetails.put("firstname", customer.getFirstName());
        userDetails.put("middlename", customer.getMiddleName());
        userDetails.put("lastname", customer.getLastName());

        Map<String, Object> jsonResponse = new HashMap<>();
        jsonResponse.put("userdetails", userDetails);
        jsonResponse.put("JWT Token", token);

        logger.info("Login successful for customer ID: {}", id);
        return jsonResponse;
    }


}
