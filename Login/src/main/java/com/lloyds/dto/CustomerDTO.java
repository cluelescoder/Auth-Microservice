package com.lloyds.dto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CustomerDTO {

    private Long id;
    private String firstName;
    private String middleName;
    private String lastName;
    private String streetAddress;
    private String city;
    private String state;
    private String postalCode;
    private String aadhar;
    private String panNo;
    private String phNo;
    private String email;
    private String password;
    private LocalDateTime createDate;
    private LocalDateTime updateDate;
    private boolean isDeleted;

    public CustomerDTO(long l, String firstName, String mail) {
        this.id = l;
        this.firstName = firstName;
        this.email = mail;
    }
}


