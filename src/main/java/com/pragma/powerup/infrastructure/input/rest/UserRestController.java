package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.dto.response.UserResponseDto;
import com.pragma.powerup.application.handler.IUserHandler;
import com.pragma.powerup.infrastructure.exceptionhandler.ErrorResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("api/usuarios")
@RequiredArgsConstructor
@Tag(name = "User Controller", description = "Endpoints para la gestión de usuarios (Administradores, Propietarios, Empleados y Clientes)")
public class UserRestController {
    private final IUserHandler userHandler;

    @Operation(summary = "Agregar un nuevo usuario propietario",
            description = "Permite a un Administrador crear un usuario con el rol de Propietario. Devuelve el usuario creado; su id es necesario para crear un restaurante en el microservicio de Plazoleta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario propietario creado", content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "403", description = "Acceso Denegado: Su rol no está autorizado para crear este tipo de usuario", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "422", description = "Usuario es menor de edad", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping("/propietarios")
    public ResponseEntity<UserResponseDto> saveOwner(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userHandler.saveOwner(userRequestDto));
    }

    @Operation(summary = "Agregar un nuevo usuario empleado",
            description = "Permite a un Propietario crear empleados para sus restaurantes. Devuelve el usuario creado; su id es necesario para asociarlo a un restaurante en el microservicio de Plazoleta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario empleado creado", content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "403", description = "Acceso Denegado: Su rol no está autorizado para crear este tipo de usuario", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "422", description = "Usuario es menor de edad", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping("/empleados")
    public ResponseEntity<UserResponseDto> saveEmployee(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userHandler.saveEmployee(userRequestDto));
    }

    @Operation(summary = "Agregar un nuevo usuario cliente",
            description = "Endpoint público para que cualquier persona pueda registrarse como cliente. Devuelve el usuario creado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario cliente creado", content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping("/clientes")
    public ResponseEntity<UserResponseDto> saveClient(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userHandler.saveClient(userRequestDto));
    }

    @Operation(summary = "Buscar un usuario por id",
            description = "Retorna la información básica del usuario. ADMINISTRADOR y EMPLEADO pueden consultar cualquier usuario; PROPIETARIO y CLIENTE solo su propio id (ADR 0015).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "403", description = "Acceso Denegado: Su rol solo permite consultar su propio usuario", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no existe", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(
            @Parameter(description = "ID del usuario a buscar", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(userHandler.getUserById(id));
    }

    @Operation(summary = "Validar rol del usuario",
            description = "Verifica si un usuario específico posee un rol determinado. Útil para comunicación entre microservicios.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verificación completada (true/false)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
    })
    @GetMapping("/check-role/{userId}/{roleName}")
    public ResponseEntity<Boolean> checkRole(
            @Parameter(description = "ID del usuario", example = "5") @PathVariable Long userId,
            @Parameter(description = "Nombre del rol como está en la base de datos: ADMINISTRADOR, PROPIETARIO, EMPLEADO o CLIENTE", example = "PROPIETARIO") @PathVariable String roleName) {
        return ResponseEntity.ok(userHandler.hasUserRole(userId, roleName));
    }
}
