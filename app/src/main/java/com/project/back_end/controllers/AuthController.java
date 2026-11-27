package com.project.back_end.controllers;

import com.project.back_end.services.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public record LoginRequest(
        @NotBlank String role,
        @NotBlank String email,
        @NotBlank String password
    ) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
        @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(auth.login(
            request.role().toUpperCase(Locale.ROOT),
            request.email().trim(),
            request.password()
        ));
    }
}
