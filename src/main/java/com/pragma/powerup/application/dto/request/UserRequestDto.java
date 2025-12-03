package com.pragma.powerup.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
public class UserRequestDto {

    @Schema(description = "Nombre del usuario", example = "Alex")
    @NotBlank(message = "El nombre es obligatorio")
    @JsonProperty("nombre")
    private String name;

    @Schema(description = "Apellido del usuario", example = "Perez")
    @NotBlank(message = "El apellido es obligatorio")
    @JsonProperty("apellido")
    private String lastName;

    @Schema(description = "Número de documento (solo digitos)", example = "12345678")
    @NotBlank(message = "El numero de documento es obligatorio")
    @Pattern(regexp = "^\\d+$", message = "El número de documento debe ser solo números")
    @JsonProperty("numero_documento")
    private String idCardNumber;

    @Schema(description = "Numero de celular (puede contener al principio '+') (máximo 13 caracteres)", example = "+573012343234")
    @NotBlank(message = "El celular es obligatorio")
    @Size(max = 13, message = "El número de celular no puede ser mayor de 13 caracteres")
    @Pattern(regexp = "^\\+?\\d+$", message = "Formato de celular no válido. Use el formato +XX...")
    @JsonProperty("celular")
    private String phoneNumber;

    @Schema(description = "Fecha de nacimiento del usuario", example = "1990-12-06")
    @NotNull(message = "La fecha de nacimiento es obligatorio")
    @DateTimeFormat
    @JsonProperty("fecha_nacimiento")
    private LocalDate birthDate;

    @Schema(description = "Correo electrónico del usuario", example = "alessandro@gmail.com")
    @NotBlank(message = "El correo electronico es obligatorio")
    @Email(message = "El formato de email no es válido")
    @JsonProperty("correo")
    private String email;

    @Schema(description = "Contraseña del usuario", example = "contraseña123*")
    @NotBlank(message = "La contraseña es obligatoria")
    @JsonProperty("clave")
    private String password;
}
