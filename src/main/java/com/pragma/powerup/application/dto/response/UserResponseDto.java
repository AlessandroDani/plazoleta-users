package com.pragma.powerup.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserResponseDto {

    @Schema(description = "Id del usuario", example = "15")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nombre del usuario", example = "Alex")
    @JsonProperty("nombre")
    private String name;

    @Schema(description = "Apellido del usuario", example = "Perez")
    @JsonProperty("apellido")
    private String lastName;

    @Schema(description = "Número de documento (solo digitos)", example = "12345678")
    @JsonProperty("numero_documento")
    private String idCardNumber;

    @Schema(description = "Numero de telefono (puede contener al principio '+')", example = "+573012343234")
    @JsonProperty("celular")
    private String phoneNumber;

    @Schema(description = "Fecha de nacimiento del usuario", example = "1990-12-06")
    @JsonProperty("fecha_nacimiento")
    private LocalDate birthDate;

    @Schema(description = "Correo electrónico del usuario", example = "alessandro@gmail.com")
    @JsonProperty("correo")
    private String email;

    @Schema(description = "Rol del usuario", example = "PROPIETARIO")
    @JsonProperty("rol")
    private RoleResponseDto role;
}
