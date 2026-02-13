package com.example.dto;

import lombok.Data;

@Data
public class AccountUpdateDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String currentPassword;
    private String newPassword;
}
