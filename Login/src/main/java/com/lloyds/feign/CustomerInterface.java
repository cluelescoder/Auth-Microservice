package com.lloyds.feign;

import com.lloyds.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@PropertySource("classpath:config.properties")
@FeignClient(name = "customer-service", url = "${lloyds.customer.service.url}") // URL can be your customer service URL
public interface CustomerInterface {

    @GetMapping("customers/{id}")
    ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id);
    @GetMapping("/customers/email/{email}")
    ResponseEntity<CustomerDTO> getCustomerByEmail(@PathVariable("email") String email);
    @PutMapping("/customers/id/{id}")
    ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @RequestBody CustomerDTO customerDTO, @RequestHeader(value = "X-Service-API-Key") String apiKey) ;
    @PutMapping("/customers/update/{id}")
    ResponseEntity<CustomerDTO> updatePassword(@PathVariable Long id, @RequestBody CustomerDTO customerDTO, @RequestHeader(value = "X-Service-API-Key") String apiKey) ;

}

