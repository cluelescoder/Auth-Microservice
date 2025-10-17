package com.lloyds.model;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class OtpDetails {
    private String otp;
    private String email;
    private LocalDateTime expiryTime;

    public OtpDetails(String otp, LocalDateTime expiryTime) {
        this.otp = otp;
        this.expiryTime = expiryTime;
    }

    public OtpDetails() {

    }
}

