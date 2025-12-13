package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.dto.response.UserResponseDto;
import com.pragma.powerup.application.handler.IUserHandler;
import com.pragma.powerup.domain.api.IUserServicePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("api/usuarios")
@RequiredArgsConstructor
public class UserRestController {
    private final IUserHandler userHandler;
    private final IUserServicePort userService;

    @Operation(summary = "Agregar un nuevo usuario propietario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario propietario creado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acceso Denegado: Su rol no está autorizado para crear este tipo de usuario", content = @Content),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content),
            @ApiResponse(responseCode = "422", description = "Usuario es menor de edad", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/propietarios")
    public ResponseEntity<Void> saveOwner(@Valid @RequestBody UserRequestDto userRequestDto) {
        userHandler.saveOwner(userRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @Operation(summary = "Agregar un nuevo usuario empleado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario empleado creado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acceso Denegado: Su rol no está autorizado para crear este tipo de usuario", content = @Content),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content),
            @ApiResponse(responseCode = "422", description = "Usuario es menor de edad", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/empleados")
    public ResponseEntity<Void> saveEmployee(@Valid @RequestBody UserRequestDto userRequestDto) {
        userHandler.saveEmployee(userRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @Operation(summary = "Agregar un nuevo usuario cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario empleado creado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Bad Request: Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Email o Documento de Identidad)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/clientes")
    public ResponseEntity<Void> saveClient(@Valid @RequestBody UserRequestDto userRequestDto) {
        userHandler.saveClient(userRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @Operation(summary = "Buscar un usuario por id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no existe", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userHandler.getUserById(id));
    }

    @Operation(summary = "Validar rol del usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario contiene el rol", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no existe o no tiene el rol", content = @Content),
    })
    @GetMapping("/check-role/{userId}/{roleName}")
    public ResponseEntity<Void> checkRole(@PathVariable Long userId, @PathVariable String roleName) {
        return userService.hasUserRole(userId, roleName) ?
                ResponseEntity.ok().build() :
                ResponseEntity.notFound().build();
    }

}
