package com.lloyds.dto;

import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;


 class CustomerDTOTest {

    private CustomerDTO customerDTO;

    @BeforeEach
     void setUp() {
        customerDTO = new CustomerDTO();
    }
    @Test
     void testDefaultConstructor() {
        CustomerDTO defaultCustomer = new CustomerDTO();
        assertNotNull(defaultCustomer, "Default constructor should create a non-null object.");
    }

    @Test
     void testParameterizedConstructor() {
        CustomerDTO parameterizedCustomer = new CustomerDTO(1L, "John", "john@example.com");
        assertEquals(1L, parameterizedCustomer.getId(), "ID should be set by the parameterized constructor.");
        assertEquals("John", parameterizedCustomer.getFirstName(), "First name should be set by the parameterized constructor.");
        assertEquals("john@example.com", parameterizedCustomer.getEmail(), "Email should be set by the parameterized constructor.");
    }

    @Test
     void testGettersAndSetters() {
        Long id = 1L;
        String firstName = "John";
        String middleName = "A.";
        String lastName = "Doe";
        String streetAddress = "123 Main St";
        String city = "Metropolis";
        String state = "NY";
        String postalCode = "12345";
        String aadhar = "1234-5678-9012";
        String panNo = "ABCDE1234F";
        String phNo = "123-456-7890";
        String email = "john.doe@example.com";
        String password = "securePassword";
        LocalDateTime createDate = LocalDateTime.now();
        LocalDateTime updateDate = LocalDateTime.now();
        boolean isDeleted = false;

        customerDTO.setId(id);
        customerDTO.setFirstName(firstName);
        customerDTO.setMiddleName(middleName);
        customerDTO.setLastName(lastName);
        customerDTO.setStreetAddress(streetAddress);
        customerDTO.setCity(city);
        customerDTO.setState(state);
        customerDTO.setPostalCode(postalCode);
        customerDTO.setAadhar(aadhar);
        customerDTO.setPanNo(panNo);
        customerDTO.setPhNo(phNo);
        customerDTO.setEmail(email);
        customerDTO.setPassword(password);
        customerDTO.setCreateDate(createDate);
        customerDTO.setUpdateDate(updateDate);
        customerDTO.setDeleted(isDeleted);

        assertEquals(id, customerDTO.getId());
        assertEquals(firstName, customerDTO.getFirstName());
        assertEquals(middleName, customerDTO.getMiddleName());
        assertEquals(lastName, customerDTO.getLastName());
        assertEquals(streetAddress, customerDTO.getStreetAddress());
        assertEquals(city, customerDTO.getCity());
        assertEquals(state, customerDTO.getState());
        assertEquals(postalCode, customerDTO.getPostalCode());
        assertEquals(aadhar, customerDTO.getAadhar());
        assertEquals(panNo, customerDTO.getPanNo());
        assertEquals(phNo, customerDTO.getPhNo());
        assertEquals(email, customerDTO.getEmail());
        assertEquals(password, customerDTO.getPassword());
        assertEquals(createDate, customerDTO.getCreateDate());
        assertEquals(updateDate, customerDTO.getUpdateDate());
        assertEquals(isDeleted, customerDTO.isDeleted());
    }
}


