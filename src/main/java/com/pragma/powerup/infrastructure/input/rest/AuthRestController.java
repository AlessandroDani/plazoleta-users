package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.LoginDto;
import com.pragma.powerup.infrastructure.exceptionhandler.ErrorResponseDto;
import com.pragma.powerup.infrastructure.out.jpa.security.config.CustomUserDetails;
import com.pragma.powerup.infrastructure.out.jpa.security.config.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Controller", description = "Endpoints para el inicio de sesión y gestión de tokens de seguridad")
public class AuthRestController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Operation(summary = "Autenticación de usuario y generación de JWT",
            description = "Permite a los usuarios autenticarse con correo y contraseña. Si las credenciales son válidas, " +
                    "devuelve un token JWT en el encabezado 'Authorization' que debe usarse en las siguientes peticiones.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa. JWT devuelto en el encabezado 'Authorization'", content = @Content),
            @ApiResponse(responseCode = "401", description = "Credenciales de inicio de sesión inválidas (Usuario o contraseña incorrectos)", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request: Formato de petición inválido", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<Void> login(
            @Valid @RequestBody
            @Schema(implementation = LoginDto.class, description = "Credenciales de acceso") LoginDto loginDto) {
        UsernamePasswordAuthenticationToken login = new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword());
        Authentication authentication = authenticationManager.authenticate(login);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String jwt = jwtUtil.create(loginDto.getEmail(), userDetails.getId(), userDetails.getRoleName());

        return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION, jwt).build();
    }
}
