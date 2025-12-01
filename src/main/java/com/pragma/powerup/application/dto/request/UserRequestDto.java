package com.pragma.powerup.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Getter
@Setter
public class UserRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    @JsonProperty("nombre")
    private String name;

    @NotBlank(message = "El apellido es obligatorio")
    @JsonProperty("apellido")
    private String lastName;

    @NotBlank(message = "El numero de documento es obligatorio")
    @JsonProperty("numero_documento")
    private String idCardNumber;

    @NotBlank(message = "El celular es obligatorio")
    @JsonProperty("celular")
    private String phoneNumber;

    @NotNull(message = "La fecha de nacimiento es obligatorio")
    @DateTimeFormat
    @JsonProperty("fecha_nacimiento")
    private LocalDate birthDate;

    @NotBlank(message = "El correo electronico es obligatorio")
    @Email
    @JsonProperty("correo")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @JsonProperty("clave")
    private String password;
}
