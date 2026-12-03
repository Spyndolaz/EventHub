package com.example.eventhub.controller;

import com.example.eventhub.dto.auth.LoginRequest;
import com.example.eventhub.dto.auth.TokenResponse;
import com.example.eventhub.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacao", description = "Login e identificacao do usuario autenticado")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica e retorna um token JWT")
    public TokenResponse login(@RequestBody @Valid LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        String token = jwtService.generate(authentication);
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                .toList();

        return new TokenResponse(
                token,
                "Bearer",
                jwtService.getExpirationMinutes(),
                authentication.getName(),
                roles
        );
    }

    @GetMapping("/me")
    @Operation(summary = "Retorna o usuario autenticado e seus perfis")
    public Map<String, Object> me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                .toList();

        return Map.of(
                "username", authentication.getName(),
                "roles", roles
        );
    }
}
