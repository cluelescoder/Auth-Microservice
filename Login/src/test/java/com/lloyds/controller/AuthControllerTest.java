package com.lloyds.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.lloyds.dto.CustomerDTO;
import com.lloyds.dto.EmailDTO;
import com.lloyds.dto.LoginRequestDTO;
import com.lloyds.exception.ExpiredTokenException;
import com.lloyds.feign.CustomerInterface;
import com.lloyds.model.OtpDetails;
import com.lloyds.security.JwtUtil;
import com.lloyds.service.RedisService;
import com.lloyds.service.impl.OtpServiceImpl;
import com.lloyds.service.impl.TokenServiceImpl;
import com.lloyds.utils.EncryptionUtils;
import com.lloyds.utils.PasswordUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;



import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
 class AuthControllerTest {

    @Mock
    private CustomerInterface customerClient;

    @Mock
    private TokenServiceImpl tokenServiceImpl;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RedisService redisService;

    @Mock
    private PasswordUtils passwordUtils;

    @Mock
    private EncryptionUtils encryptionUtils;

    @Mock
    private OtpServiceImpl otpService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private PubSubTemplate pubSubTemplate;

    @InjectMocks
    private AuthController authController;

    private LoginRequestDTO loginRequest;
    private CustomerDTO customerDTO;
    private OtpDetails otpDetails;
    private EmailDTO emailDTO;

    @BeforeEach
     void setUp() {
        loginRequest = new LoginRequestDTO();
        loginRequest.setId(1L);
        loginRequest.setPassword("encryptedPassword");

        customerDTO = new CustomerDTO();
        customerDTO.setId(1L);
        customerDTO.setEmail("test@example.com");
        customerDTO.setPassword("hashedPassword");
        customerDTO.setFirstName("John");
        customerDTO.setMiddleName("Doe");
        customerDTO.setLastName("Smith");

        otpDetails = new OtpDetails();
        otpDetails.setEmail("test@example.com");
        otpDetails.setOtp("123456");

        emailDTO = new EmailDTO();
        emailDTO.setType("otp");
        emailDTO.setName("John Doe Smith");
        emailDTO.setMail("test@example.com");
        emailDTO.setSubject("Your One-Time Password (OTP) for Secure Verification");
        emailDTO.setMessageContent("Your OTP: 123456");
    }

    private static Stream<ResponseEntity<CustomerDTO>> provideCustomerNotFoundResponses() {
        return Stream.of(
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null), // Case 1: HTTP 404 response with null body
                null // Case 2: Completely null response
        );
    }

    @Test
    void testLogin_Success() throws Exception {
        for (String middleName : new String[]{null, "TestMiddleName"}) {
            // Arrange
            customerDTO.setMiddleName(middleName);
            loginRequest.setId(100001L);
            when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
            when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(customerDTO));
            when(passwordUtils.isPasswordCorrect(anyString(), anyString())).thenReturn(true);
            when(otpService.generateOtp(anyString())).thenReturn("123456");
            when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenReturn("jsonMessage");

            // Act
            ResponseEntity<?> response = authController.login(loginRequest);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(pubSubTemplate, times(1)).publish(anyString(), anyString());
            verify(otpService, times(1)).storeOtp(anyString(), anyString());

            // Reset mocks for the next iteration
            reset(pubSubTemplate, otpService);
        }
    }


    @Test
     void testLogin_UserNotFound() throws Exception {
        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testLogin_StorePasswordNull() throws Exception {
        customerDTO.setPassword(null);
        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.status(HttpStatus.OK).body(customerDTO));

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }


    @Test
    void testLogin_UserNotFoundNull() throws Exception {
        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.status(HttpStatus.OK).body(null));

        ResponseEntity<?> response = authController.login(loginRequest);

        assertInstanceOf(Map.class, response.getBody()); // Ensures it's a Map
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Customer not found with ID: 1", responseBody.get("error"));
        assertEquals(404, responseBody.get("status"));

    }

    @Test
     void testLogin_InvalidPassword() throws Exception {
        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(customerDTO));
        when(passwordUtils.isPasswordCorrect(anyString(), anyString())).thenReturn(false);

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
     void testLogin_JsonProcessingException() throws Exception {
        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(customerDTO));
        when(passwordUtils.isPasswordCorrect(anyString(), anyString())).thenReturn(true);
        when(otpService.generateOtp(anyString())).thenReturn("123456");
        when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenThrow(JsonProcessingException.class);

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideCustomerDetails")
    void testResendOtp_Success(CustomerDTO customer) throws JsonProcessingException {
        lenient().when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(customer));
        lenient().when(otpService.generateOtp(anyString())).thenReturn("123456");
        lenient().when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenReturn("jsonMessage");

        ResponseEntity<String> response = authController.resendOtp(otpDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pubSubTemplate, times(1)).publish(anyString(), anyString());
    }

    private static Stream<CustomerDTO> provideCustomerDetails() {
        CustomerDTO customerWithMiddleName = new CustomerDTO();
        customerWithMiddleName.setId(100001L);
        customerWithMiddleName.setEmail("test@example.com");
        customerWithMiddleName.setPassword("hashedPassword");
        customerWithMiddleName.setFirstName("John");
        customerWithMiddleName.setMiddleName("Doe");
        customerWithMiddleName.setLastName("Smith");

        CustomerDTO customerWithoutMiddleName = new CustomerDTO();
        BeanUtils.copyProperties(customerWithMiddleName, customerWithoutMiddleName);
        customerWithoutMiddleName.setMiddleName(null);

        return Stream.of(customerWithMiddleName, customerWithoutMiddleName);
    }



    @ParameterizedTest
    @MethodSource("provideCustomerNotFoundResponses")
    void testResendOtp_CustomerNotFound(ResponseEntity<CustomerDTO> mockResponse) {
        when(customerClient.getCustomerByEmail(anyString())).thenReturn(mockResponse);

        ResponseEntity<String> response = authController.resendOtp(otpDetails);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testResendOtp_JsonProcessingException() throws JsonProcessingException {
        when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(customerDTO));
        when(otpService.generateOtp(anyString())).thenReturn("123456");
        when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenThrow(new JsonProcessingException("Serialization error") {});

        ResponseEntity<String> response = authController.resendOtp(otpDetails);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to send OTP", response.getBody());
    }

    @Test
     void testVerifyOtp_Success() {
        when(otpService.verifyOtp(anyString(), anyString())).thenReturn(true);
        when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(customerDTO));
        when(jwtUtil.generateToken(anyInt())).thenReturn("jwtToken");

        ResponseEntity<Map<String, String>> response = authController.verifyOtp(otpDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("OTP verified successfully", Objects.requireNonNull(response.getBody()).get("message"));
        assertEquals("jwtToken", response.getBody().get("jwt_token"));
    }

    @Test
    void testVerifyOtp_CustomerNotFound() {
        when(otpService.verifyOtp(anyString(), anyString())).thenReturn(true);
        when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(null));

        ResponseEntity<Map<String, String>> response = authController.verifyOtp(otpDetails);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Customer not found for given mail", Objects.requireNonNull(response.getBody()).get("message"));
    }


    @Test
     void testVerifyOtp_InvalidOtp() {
        when(otpService.verifyOtp(anyString(), anyString())).thenReturn(false);

        ResponseEntity<Map<String, String>> response = authController.verifyOtp(otpDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid or expired OTP.", Objects.requireNonNull(response.getBody()).get("message"));
    }

//    @Test
//    public void testVerifyOtp_CustomerNotFound() {
//        when(otpService.verifyOtp(anyString(), anyString())).thenReturn(true);
//        when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
//
//        ResponseEntity<Map<String, String>> response = authController.verifyOtp(otpDetails);
//
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertEquals("Customer not found", response.getBody().get("message"));
//    }

    @Test
     void testGetCustomerById_Success() throws JsonProcessingException {
        Map<String, Long> requestBody = new HashMap<>();
        requestBody.put("customerID", 1L);

        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(customerDTO));
        when(tokenServiceImpl.createPasswordResetToken(anyString())).thenReturn("resetToken");
        when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenReturn("jsonMessage");

        ResponseEntity<Map<String, String>> response = authController.getCustomerById(requestBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pubSubTemplate, times(1)).publish(anyString(), anyString());
    }

    @Test
     void testGetCustomerById_CustomerNotFound() {
        Map<String, Long> requestBody = new HashMap<>();
        requestBody.put("customerID", 1L);

        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));

        ResponseEntity<Map<String, String>> response = authController.getCustomerById(requestBody);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
     void testConfirmPasswordReset_Success() throws Exception {
        Map<String, String> payload = new HashMap<>();
        payload.put("token", "resetToken");
        payload.put("password", "encryptedPassword");

        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(tokenServiceImpl.validateToken(anyString())).thenReturn(true);
        when(tokenServiceImpl.getEmailFromToken(anyString())).thenReturn("test@example.com");
        when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(customerDTO));
//        when(passwordUtils.hashPassword(anyString())).thenReturn("hashedPassword");
        when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenReturn("jsonMessage");

        ResponseEntity<Object> response = authController.confirmPasswordReset(payload);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pubSubTemplate, times(1)).publish(anyString(), anyString());
    }

    @Test
     void testConfirmPasswordReset_InvalidToken() throws Exception {
        Map<String, String> payload = new HashMap<>();
        payload.put("token", "invalidToken");
        payload.put("password", "encryptedPassword");

        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(tokenServiceImpl.validateToken(anyString())).thenReturn(false);

        ResponseEntity<Object> response = authController.confirmPasswordReset(payload);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
     void testShowResetPasswordPage_Success() {
        when(tokenServiceImpl.validateToken(anyString())).thenReturn(true);

        ResponseEntity<String> response = authController.showResetPasswordPage("validToken");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
     void testShowResetPasswordPage_InvalidToken() {
        when(tokenServiceImpl.validateToken(anyString())).thenReturn(false);

        ResponseEntity<String> response = authController.showResetPasswordPage("invalidToken");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
     void testUpdatePassword_Success() throws Exception {
        Map<String, String> payload = new HashMap<>();
        payload.put("currentPassword", "encryptedCurrentPassword");
        payload.put("newPassword", "encryptedNewPassword");
        payload.put("confirmPassword", "encryptedConfirmPassword");

        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(jwtUtil.extractId(anyString())).thenReturn("1");

        // Ensure correct matcher usage for Long parameter
        when(customerClient.getCustomerById(any(Long.class))).thenReturn(ResponseEntity.ok(customerDTO));

        when(passwordUtils.isPasswordCorrect(anyString(), anyString())).thenReturn(true);
//        when(passwordUtils.hashPassword(anyString())).thenReturn("hashedPassword");
        when(objectMapper.writeValueAsString(any(EmailDTO.class))).thenReturn("jsonMessage");

        ResponseEntity<String> response = authController.updatePassword(payload, "Bearer jwtToken");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pubSubTemplate, times(1)).publish(anyString(), anyString());
    }



    @Test
     void testUpdatePassword_InvalidCurrentPassword() throws Exception {
        Map<String, String> payload = new HashMap<>();
        payload.put("currentPassword", "encryptedCurrentPassword");
        payload.put("newPassword", "encryptedNewPassword");
        payload.put("confirmPassword", "encryptedConfirmPassword");

        when(encryptionUtils.decrypt(anyString())).thenReturn("decryptedPassword");
        when(jwtUtil.extractId(anyString())).thenReturn("1");
        when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.ok(customerDTO));
        when(passwordUtils.isPasswordCorrect(anyString(), anyString())).thenReturn(false);

        ResponseEntity<String> response = authController.updatePassword(payload, "Bearer jwtToken");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
     void testLogout_Success() {
        when(jwtUtil.extractId(anyString())).thenReturn("1");
        when(jwtUtil.extractJti(anyString())).thenReturn("jti");
        when(redisService.isTokenBlacklisted(anyString())).thenReturn(false);

        ResponseEntity<?> response = authController.logout("Bearer jwtToken");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(redisService, times(1)).blacklistToken(anyString(), anyString());
    }

    @Test
     void testLogout_TokenAlreadyBlacklisted() {
        when(jwtUtil.extractJti(anyString())).thenReturn("jti");
        when(redisService.isTokenBlacklisted(anyString())).thenReturn(true);

        ResponseEntity<?> response = authController.logout("Bearer jwtToken");

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
     void testLogout_ExpiredToken() {
        when(jwtUtil.extractJti(anyString())).thenThrow(ExpiredTokenException.class);

        ResponseEntity<?> response = authController.logout("Bearer jwtToken");

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void testLogout_MissingAuthorizationHeader() {
        ResponseEntity<?> response = authController.logout(null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody()); // Ensure response body is not null
    }

    @Test
    void testLogout_InvalidAuthorizationHeaderFormat() {
        ResponseEntity<?> response = authController.logout("InvalidTokenFormat");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody()); // Ensure response body is not null
    }



    @ParameterizedTest
    @MethodSource("provideInvalidPasswords")
    void testUpdatePassword_MissingRequiredFields(Map<String, String> payload) throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {

        when(encryptionUtils.decrypt(payload.get("currentPassword"))).thenReturn(payload.get("currentPassword") != null ? "currentPassword" : null);
        when(encryptionUtils.decrypt(payload.get("newPassword"))).thenReturn(payload.get("newPassword") != null ? "newPassword" : null);
        when(encryptionUtils.decrypt(payload.get("confirmPassword"))).thenReturn(payload.get("confirmPassword") != null ? "confirmPassword" : null);

        ResponseEntity<String> response = authController.updatePassword(payload, "Bearer some-token");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("All fields are required", response.getBody());
    }

    private static Stream<Map<String, String>> provideInvalidPasswords() {
        return Stream.of(
                createMap(null, "encryptedNewPassword", "encryptedConfirmPassword"),
                createMap("encryptedCurrentPassword", null, "encryptedConfirmPassword"),
                createMap("encryptedCurrentPassword", "encryptedNewPassword", null)
        );
    }

    private static Map<String, String> createMap(String currentPassword, String newPassword, String confirmPassword) {
        Map<String, String> map = new HashMap<>();
        map.put("currentPassword", currentPassword);
        map.put("newPassword", newPassword);
        map.put("confirmPassword", confirmPassword);
        return map;
    }




    @Test
   void testUpdatePassword_NewPasswordMismatch() throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
      Map<String, String> payload = new HashMap<>();
      payload.put("currentPassword", "encryptedCurrentPassword");
      payload.put("newPassword", "encryptedNewPassword1");
      payload.put("confirmPassword", "encryptedNewPassword2");

      when(encryptionUtils.decrypt("encryptedCurrentPassword")).thenReturn("currentPassword");
      when(encryptionUtils.decrypt("encryptedNewPassword1")).thenReturn("newPassword1");
      when(encryptionUtils.decrypt("encryptedNewPassword2")).thenReturn("newPassword2");

      ResponseEntity<String> response = authController.updatePassword(payload, "Bearer some-token");

      assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
      assertEquals("New password and confirm password do not match", response.getBody());
   }

   @Test
   void testUpdatePassword_CustomerNotFound() throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
      Map<String, String> payload = new HashMap<>();
      payload.put("currentPassword", "encryptedCurrentPassword");
      payload.put("newPassword", "encryptedNewPassword");
      payload.put("confirmPassword", "encryptedNewPassword");

      when(encryptionUtils.decrypt(anyString())).thenReturn("currentPassword", "newPassword", "newPassword");
      when(jwtUtil.extractId(anyString())).thenReturn("1");
      when(customerClient.getCustomerById(anyLong())).thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));

      ResponseEntity<String> response = authController.updatePassword(payload, "Bearer some-token");

      assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
      assertEquals("Customer not found", response.getBody());
   }


   @Test
   void testUpdatePassword_CustomerWithoutMiddleName() throws Exception {
      Map<String, String> payload = new HashMap<>();
      payload.put("currentPassword", "encryptedCurrentPassword");
      payload.put("newPassword", "encryptedNewPassword");
      payload.put("confirmPassword", "encryptedNewPassword");

      CustomerDTO customerWithoutMiddleName = new CustomerDTO();
      customerWithoutMiddleName.setId(1L);
      customerWithoutMiddleName.setFirstName("John");
      customerWithoutMiddleName.setMiddleName(null);
      customerWithoutMiddleName.setLastName("Smith");
      customerWithoutMiddleName.setEmail("test@example.com");
      customerWithoutMiddleName.setPassword("hashedPassword");

      when(encryptionUtils.decrypt(anyString()))
              .thenReturn("currentPassword")
              .thenReturn("newPassword")
              .thenReturn("newPassword");

      when(jwtUtil.extractId(anyString())).thenReturn("1");

      when(customerClient.getCustomerById(Mockito.any(Long.class)))
              .thenReturn(ResponseEntity.ok(customerWithoutMiddleName));

      when(passwordUtils.isPasswordCorrect(anyString(), anyString()))
              .thenReturn(true);

      try (MockedStatic<PasswordUtils> mockedPasswordUtils = Mockito.mockStatic(PasswordUtils.class)) {
         mockedPasswordUtils.when(() -> PasswordUtils.hashPassword(anyString()))
                 .thenReturn("hashedNewPassword");

         ResponseEntity<String> response = authController.updatePassword(payload, "Bearer some-token");

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertEquals("Password updated successfully", response.getBody());
      }
   }


   @Test
   void testConfirmPasswordReset_MissingTokenOrPassword() throws Exception {
      Map<String, String> payload1 = new HashMap<>();
      payload1.put("token", null);
      payload1.put("password", "encryptedNewPassword");

      Map<String, String> payload2 = new HashMap<>();
      payload2.put("token", "");
      payload2.put("password", "encryptedNewPassword");

      Map<String, String> payload3 = new HashMap<>();
      payload3.put("token", "validToken");
      payload3.put("password", null);

      Map<String, String> payload4 = new HashMap<>();
      payload4.put("token", "validToken");
      payload4.put("password", "");

      List<Map<String, String>> testCases = List.of(payload1, payload2, payload3, payload4);

      for (Map<String, String> payload : testCases) {
         ResponseEntity<Object> response = authController.confirmPasswordReset(payload);
         assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
         assertEquals("Token and new password are required.", response.getBody());
      }
   }

    @Test
    void testConfirmPasswordReset_GeneralException() throws Exception {
        // Arrange
        Map<String, String> payload = new HashMap<>();
        payload.put("token", "validToken");
        payload.put("password", "encryptedPassword");

        // Mock decryption to throw an exception
        when(encryptionUtils.decrypt(anyString())).thenThrow(new RuntimeException("Decryption failed"));

        // Act
        ResponseEntity<Object> response = authController.confirmPasswordReset(payload);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to process the request.", response.getBody());
    }



   @Test
   void testConfirmPasswordReset_CustomerNotFound() throws Exception {
      Map<String, String> payload = new HashMap<>();
      payload.put("token", "validToken");
      payload.put("password", "encryptedNewPassword");

      when(encryptionUtils.decrypt(anyString())).thenReturn("newPassword");
      when(tokenServiceImpl.validateToken(anyString())).thenReturn(true);
      when(tokenServiceImpl.getEmailFromToken(anyString())).thenReturn("test@example.com");

      // Simulate customer not found
      when(customerClient.getCustomerByEmail(anyString())).thenReturn(ResponseEntity.ok(null));

      ResponseEntity<Object> response = authController.confirmPasswordReset(payload);

      assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
      assertEquals("Customer not found.", response.getBody());
   }


   @Test
   void testGetCustomerById_CustomerIdNull() throws Exception {
      Map<String, Long> requestBody = new HashMap<>();
      requestBody.put("customerID", null);

      ResponseEntity<Map<String, String>> response = authController.getCustomerById(requestBody);

      assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
      assertEquals("Customer ID is required", response.getBody().get("error"));
   }

   @Test
   void testGetCustomerById_CustomerWithoutMiddleName() throws Exception {
      Map<String, Long> requestBody = new HashMap<>();
      requestBody.put("customerID", 123L);

      CustomerDTO customer = new CustomerDTO();
      customer.setFirstName("John");
      customer.setMiddleName(null); // No middle name
      customer.setLastName("Doe");
      customer.setEmail("john.doe@example.com");

      when(customerClient.getCustomerById(123L)).thenReturn(ResponseEntity.ok(customer));
      when(tokenServiceImpl.createPasswordResetToken(anyString())).thenReturn("mockToken");

      ResponseEntity<Map<String, String>> response = authController.getCustomerById(requestBody);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertEquals("j*******@e******e.com", response.getBody().get("maskedEmail")); // Assuming maskEmail works
   }


   @Test
   void testGetCustomerById_CustomerWithMiddleName() throws Exception {
      Map<String, Long> requestBody = new HashMap<>();
      requestBody.put("customerID", 123L);

      CustomerDTO customer = new CustomerDTO();
      customer.setFirstName("John");
      customer.setMiddleName("Michael");
      customer.setLastName("Doe");
      customer.setEmail("john.doe@example.com");

      when(customerClient.getCustomerById(123L)).thenReturn(ResponseEntity.ok(customer));
      when(tokenServiceImpl.createPasswordResetToken(anyString())).thenReturn("mockToken");

      ResponseEntity<Map<String, String>> response = authController.getCustomerById(requestBody);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertEquals("j*******@e******e.com", response.getBody().get("maskedEmail"));
   }


    @Test
    void testMaskEmail_DotAtStartOfDomain() {
        String email = "user@.com";
        String masked = authController.maskEmail(email);
        assertEquals(email, masked, "Email should remain unchanged if '.' is at index 0 in domain");
    }
    @Test
    void testMaskEmail_MissingDotInDomain() {
        String email = "user@examplecom";
        String masked = authController.maskEmail(email);
        assertEquals(email, masked, "Email should remain unchanged if '.' is missing in domain");
    }
    @Test
    void testMaskEmail_AtSymbolAtStart() {
        String email = "@example.com";
        String masked = authController.maskEmail(email);
        assertEquals(email, masked, "Email should remain unchanged if '@' is at index 0");
    }
    @Test
    void testMaskEmail_MissingAtSymbol() {
        String email = "invalidemail.com";
        String masked = authController.maskEmail(email);
        assertEquals(email, masked, "Email should remain unchanged if '@' is missing");
    }


}