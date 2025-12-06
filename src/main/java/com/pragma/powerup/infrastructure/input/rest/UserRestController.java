package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.handler.IUserHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("api/usuario")
@RequiredArgsConstructor
public class UserRestController {
    private final IUserHandler userHandler;

//    @Operation(summary = "Agregar un nuevo usuario")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "201", description = "Usuario creado", content = @Content),
//            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o usuario no es mayor de edad", content = @Content),
//            @ApiResponse(responseCode = "409", description = "Usuario ya existe (Documento ya registrado)", content = @Content),
//            @ApiResponse(responseCode = "500", description = "Error interno del servidor (Ej: Rol de configuración 'PROPIETARIO' no encontrado)", content = @Content)
//    })
//    @PostMapping
//    public ResponseEntity<Void> saveUser(@Valid @RequestBody UserRequestDto userRequestDto) {
//        userHandler.saveUser(userRequestDto);
//        return new ResponseEntity<>(HttpStatus.CREATED);
//    }

    @PostMapping("/propietario")
    public ResponseEntity<Void> saveOwner(@Valid @RequestBody UserRequestDto userRequestDto) {
        userHandler.saveOwner(userRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/empleado")
    public ResponseEntity<Void> saveEmployee(@Valid @RequestBody UserRequestDto userRequestDto) {
        userHandler.saveEmployee(userRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
