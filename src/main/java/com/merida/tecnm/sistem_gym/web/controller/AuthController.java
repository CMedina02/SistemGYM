package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.dto.AuthenticationRequest;
import com.merida.tecnm.sistem_gym.domain.dto.AuthenticationResponse;
import com.merida.tecnm.sistem_gym.web.exception.ApiError;
import com.merida.tecnm.sistem_gym.web.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Login público y emisión de JWT")
public class AuthController {
    private final AuthenticationManager manager;
    private final JwtUtil jwt;

    public AuthController(AuthenticationManager manager, JwtUtil jwt) {
        this.manager = manager;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales con BCrypt y devuelve un JWT. En Authorize pega únicamente accessToken, sin el prefijo Bearer. Las cuentas de ejemplo se crean solo con el perfil local.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthenticationRequest.class),
                            examples = {
                                    @ExampleObject(name = "ADMIN local", value = "{\"username\":\"admin\",\"password\":\"AdminGym2026!\"}"),
                                    @ExampleObject(name = "USER local", value = "{\"username\":\"user\",\"password\":\"UserGym2026!\"}")
                            })))
    @ApiResponse(responseCode = "200", description = "JWT, tipo Bearer y vigencia en segundos")
    @ApiResponse(responseCode = "400", description = "Campos obligatorios ausentes o inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas o usuario inactivo", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest request) {
        var authentication = manager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.getUsername(), request.getPassword()));
        var user = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(new AuthenticationResponse(jwt.generateToken(user), jwt.getExpirationSeconds()));
    }
}
