package com.pragma.powerup.application.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserResponseDto {
    private String name;
    private String lastName;
    private String idCardNumber;
    private String phoneNumber;
    private LocalDate birthDate;
    private String email;
}
