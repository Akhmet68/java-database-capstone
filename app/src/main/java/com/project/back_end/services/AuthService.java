package com.project.back_end.services;

import com.project.back_end.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@Service
public class AuthService {

    private final AdminRepository admins;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(
        AdminRepository admins,
        DoctorRepository doctors,
        PatientRepository patients,
        PasswordEncoder encoder,
        TokenService tokens
    ) {
        this.admins = admins;
        this.doctors = doctors;
        this.patients = patients;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public Map<String, Object> login(
        String role, String email, String password
    ) {
        String storedPassword = switch (role) {
            case "ADMIN" -> admins.findByUsername(email)
                .map(a -> a.getPassword()).orElse("");
            case "DOCTOR" -> doctors.findByEmail(email)
                .map(d -> d.getPassword()).orElse("");
            case "PATIENT" -> patients.findByEmail(email)
                .map(p -> p.getPassword()).orElse("");
            default -> "";
        };

        if (storedPassword.isBlank() ||
            !encoder.matches(password, storedPassword)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid credentials"
            );
        }

        return Map.of(
            "success", true,
            "role", role,
            "email", email,
            "token", tokens.generateToken(email, role)
        );
    }

    public String requireRole(String authorization, String role) {
        if (authorization == null ||
            !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Missing token"
            );
        }

        String token = authorization.substring(7);

        if (!tokens.validateToken(token)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid token"
            );
        }

        if (!role.equals(tokens.extractRole(token))) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied"
            );
        }

        return tokens.extractEmail(token);
    }
}
