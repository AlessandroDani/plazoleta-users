package com.pragma.powerup.application.dto.request;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Email;
import java.time.LocalDate;

@Getter
@Setter
public class UserRequestDto {
    @NonNull
    private String name;

    @NonNull
    private String lastName;

    @NonNull
    private String idCardNumber;

    @NonNull
    private String phoneNumber;

    @NonNull @DateTimeFormat
    private LocalDate birthDate;

    @NonNull @Email
    private String email;

    @NonNull
    private String password;
}
