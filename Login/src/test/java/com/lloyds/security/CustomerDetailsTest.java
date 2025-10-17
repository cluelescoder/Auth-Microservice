package com.lloyds.security;

import com.lloyds.dto.CustomerDTO;
import com.lloyds.exception.UserNotFoundException;
import com.lloyds.feign.CustomerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

 class CustomerDetailsTest {

    @Mock
    private CustomerInterface customerFeignClient;

    @InjectMocks
    private CustomerDetails customerDetails;

    @BeforeEach
     void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
     void testLoadUserByUsername_Success() {
        // Arrange
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setId(123L);
        customerDTO.setPassword("password");
        when(customerFeignClient.getCustomerById(123L)).thenReturn(ResponseEntity.ok(customerDTO));

        // Act
        UserDetails userDetails = customerDetails.loadUserByUsername("123");

        // Assert
        assertNotNull(userDetails, "UserDetails should not be null");
        assertEquals("123", userDetails.getUsername(), "Username should match the customer ID");
        assertEquals("password", userDetails.getPassword(), "Password should match the customer's password");
    }

    @Test
     void testLoadUserByUsername_InvalidIdFormat() {
        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerDetails.loadUserByUsername("abc"));

        assertEquals("Invalid ID format: abc", exception.getMessage(), "Exception message should indicate invalid ID format");
    }

    @Test
     void testLoadUserByUsername_NullOrEmptyId() {
        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerDetails.loadUserByUsername(null));

        assertEquals("Customer ID is null or empty.", exception.getMessage(), "Exception message should indicate null or empty ID");

        exception = assertThrows(UserNotFoundException.class, () -> customerDetails.loadUserByUsername(""));

        assertEquals("Customer ID is null or empty.", exception.getMessage(), "Exception message should indicate null or empty ID");
    }

    @Test
     void testLoadUserByUsername_UserNotFound() {
        // Arrange
        when(customerFeignClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(null));

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerDetails.loadUserByUsername("123"));

        assertEquals("Customer not found with ID: 123", exception.getMessage(), "Exception message should indicate user not found");
    }
}
