package com.lloyds.service;

import com.lloyds.dto.CustomerDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface LoginService {
    ResponseEntity<CustomerDTO> getCustomerById(Long id);
    String getCustomerFullName(Long id);
    Map<String, Object> login(Long id, String password);
}
