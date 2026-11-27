package com.project.back_end.controllers;

import com.project.back_end.models.Doctor;
import com.project.back_end.services.*;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctors;
    private final AuthService auth;

    public DoctorController(
        DoctorService doctors,
        AuthService auth
    ) {
        this.doctors = doctors;
        this.auth = auth;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getDoctors() {
        return ResponseEntity.ok(doctors.getAllDoctors());
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Map<String, Object>>> filterDoctors(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String specialty,
        @RequestParam(required = false) String time
    ) {
        return ResponseEntity.ok(
            doctors.filterDoctors(name, specialty, time)
        );
    }

    @GetMapping("/{doctorId}/availability/{date}")
    public ResponseEntity<Map<String, Object>> getAvailability(
        @PathVariable Long doctorId,
        @PathVariable
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date,
        @RequestHeader(value = "Authorization", required = false)
        String token
    ) {
        auth.requireRole(token, "PATIENT");

        return ResponseEntity.ok(Map.of(
            "success", true,
            "doctorId", doctorId,
            "date", date,
            "availableTimes",
            doctors.getAvailableSlots(doctorId, date)
        ));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addDoctor(
        @RequestHeader(value = "Authorization", required = false)
        String token,
        @Valid @RequestBody Doctor doctor
    ) {
        auth.requireRole(token, "ADMIN");

        return ResponseEntity.status(201)
            .body(doctors.addDoctor(doctor));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
        @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
            doctors.login(request.email(), request.password())
        );
    }

    public record LoginRequest(
        @jakarta.validation.constraints.NotBlank String email,
        @jakarta.validation.constraints.NotBlank String password
    ) {}
}
