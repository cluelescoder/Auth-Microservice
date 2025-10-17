Feature: Authentication and Authorization

  Scenario: Successful login
    Given a user with ID "user123" and password "password123"
    When the user attempts to log in
    Then the user should receive a successful login response with OTP generation

  Scenario: Login with incorrect credentials
    Given a user with incorrect ID "user123" or password "wrongpassword"
    When the user attempts to log in
    Then the user should receive an "Invalid credentials" error

  Scenario: User not found
    Given a user with ID "unknownUser"
    When the user attempts to log in
    Then the user should receive an "User not found" error

  Scenario: Request OTP for login
    Given a user with email "user@example.com"
    When the user requests an OTP
    Then an OTP should be sent to the user's email

  Scenario: Successful OTP verification
    Given a user has received an OTP at "user@example.com"
    When the user submits the correct OTP
    Then the system should verify the OTP and return a JWT token

  Scenario: Failed OTP verification
    Given a user submits an incorrect OTP "123456" for "user@example.com"
    When the user attempts OTP verification
    Then the system should return an "Invalid OTP" error

  Scenario: Logout
    Given a logged-in user with a valid token
    When the user logs out
    Then the token should be blacklisted and the user logged out successfully

  Scenario: Forgot password request
    Given a user requests a password reset with email "user@example.com"
    When the system generates a password reset link for "user@example.com"
    Then an email should be sent to "user@example.com" with the reset link

  Scenario: Reset password with valid token
    Given a user receives a valid reset token for "user@example.com"
    When the user submits a new password "NewPass@123" with the token
    Then the password should be successfully updated for "user@example.com"

  Scenario: Reset password with invalid or expired token
    Given a user submits an invalid or expired token "invalid-token-123"
    When the user attempts to reset their password
    Then the system should return an invalid token error
