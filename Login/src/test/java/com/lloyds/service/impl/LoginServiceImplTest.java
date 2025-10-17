package com.lloyds.service.impl;

import com.lloyds.dto.CustomerDTO;
import com.lloyds.exception.UserNotFoundException;
import com.lloyds.feign.CustomerInterface;
import com.lloyds.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceImplTest {

    @Mock
    private CustomerInterface customerFeignClient;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private LoginServiceImpl loginService;

    private CustomerDTO customer;

    @BeforeEach
    void setUp() {
        customer = new CustomerDTO();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setMiddleName("A.");
        customer.setLastName("Doe");
        customer.setPassword("password123");
    }

    @Test
    void testGetCustomerById_Success() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        ResponseEntity<CustomerDTO> response = loginService.getCustomerById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(customer, response.getBody());
    }

    @Test
    void testGetCustomerById_NullResponse() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerById(1L));
        assertEquals("Customer not found for ID: 1", exception.getMessage());
    }

    @Test
    void testGetCustomerById_NullBody() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerById(1L));
        assertEquals("Customer not found for ID: 1", exception.getMessage());
    }

    @Test
    void testGetCustomerFullName_Success() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        String fullName = loginService.getCustomerFullName(1L);
        assertEquals("John A. Doe", fullName);
    }

    @Test
    void testGetCustomerFullName_NoMiddleName() {
        customer.setMiddleName(null);
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        String fullName = loginService.getCustomerFullName(1L);
        assertEquals("John Doe", fullName);
    }

    @Test
    void testGetCustomerFullName_EmptyFirstName() {
        customer.setFirstName("");
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerFullName(1L));
        assertEquals("Customer's first name is null or empty for ID: 1", exception.getMessage());
    }

    @Test
    void testGetCustomerFullName_EmptyLastName() {
        customer.setLastName("");
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerFullName(1L));
        assertEquals("Customer's last name is null or empty for ID: 1", exception.getMessage());
    }

    @Test
    void testGetCustomerFullName_EmptyMiddleName() {
        // Arrange
        customer.setFirstName("John");
        customer.setMiddleName(""); // Middle name is empty but not null
        customer.setLastName("Doe");

        when(customerFeignClient.getCustomerById(1L))
                .thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        // Act
        String fullName = loginService.getCustomerFullName(1L);

        // Assert
        assertEquals("John Doe", fullName); // Should return only first and last name
    }


    @Test
    void testLogin_Success() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));
        when(jwtUtil.generateToken(1)).thenReturn("mocked-token");

        Map<String, Object> response = loginService.login(1L, "password123");

        assertNotNull(response);
        assertEquals("John", ((Map<?, ?>) response.get("userdetails")).get("firstname"));
        assertEquals("A.", ((Map<?, ?>) response.get("userdetails")).get("middlename"));
        assertEquals("Doe", ((Map<?, ?>) response.get("userdetails")).get("lastname"));
        assertEquals("mocked-token", response.get("JWT Token"));
    }

    @Test
    void testLogin_InvalidPassword() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.login(1L, "wrongpassword"));
        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void testLogin_CustomerNotFound() {
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(null, HttpStatus.NOT_FOUND));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.login(1L, "password123"));
        assertEquals("Customer not found for ID: 1", exception.getMessage());
    }

    @Test
    void testLogin_NullPassword() {
        customer.setPassword(null);
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.login(1L, "password123"));
        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void testGetCustomerFullName_NullFirstName() {
        customer.setFirstName(null); // Set firstName to null
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerFullName(1L));
        assertEquals("Customer's first name is null or empty for ID: 1", exception.getMessage());
    }

    @Test
    void testGetCustomerFullName_NullLastName() {
        // Arrange
        customer.setLastName(null); // Set lastName to null
        when(customerFeignClient.getCustomerById(1L)).thenReturn(new ResponseEntity<>(customer, HttpStatus.OK));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> loginService.getCustomerFullName(1L));
        assertEquals("Customer's last name is null or empty for ID: 1", exception.getMessage());
    }









//    @Test
//    void testLogin_ResponseIsNull_ShouldThrowUserNotFoundException() {
//        LoginServiceImpl spyService = spy(loginService);
//        doReturn(null).when(spyService).getCustomerById(anyLong());
//
//        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
//                () -> spyService.login(anyLong(), anyString()));
//
//        assertTrue(exception.getMessage().contains("Customer not found with ID"));
//    }
//
//    @Test
//    void testLogin_ResponseBodyIsNull_ShouldThrowUserNotFoundException() {
//        LoginServiceImpl spyService = spy(loginService);
//        doReturn(ResponseEntity.ok(null)).when(spyService).getCustomerById(anyLong());
//
//        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
//                () -> spyService.login(anyLong(), anyString()));
//
//        assertTrue(exception.getMessage().contains("Customer not found with ID"));
//    }
}
