package com.pragma.powerup.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class LoginDto {

    @Schema(description = "Correo electrónico del usuario", example = "alessandro@gmail.com")
    @NotBlank(message = "El correo electronico es obligatorio")
    @Email(message = "El formato de email no es válido")
    @JsonProperty("correo")
    private String correo;

    @Schema(description = "Contraseña del usuario", example = "contraseña123*")
    @NotBlank(message = "La contraseña es obligatoria")
    @JsonProperty("clave")
    private String password;
}
