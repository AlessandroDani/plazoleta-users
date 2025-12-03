package com.pragma.powerup.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleResponseDto {
    private Long id;

    @Schema(description = "Nombre del rol del usuario", example = "PROPIETARIO")
    @JsonProperty("nombre")
    private String name;

    @Schema(description = "Descripcion del rol del usuario", example = "Dueño de un restaurante, puede crear y modificar su propio restaurante")
    @JsonProperty("descripcion")
    private String description;
}
