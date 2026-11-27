package com.project.back_end.controllers;

import com.project.back_end.services.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointments;
    private final AuthService auth;

    public AppointmentController(
        AppointmentService appointments,
        AuthService auth
    ) {
        this.appointments = appointments;
        this.auth = auth;
    }

    public record BookingRequest(
        @NotNull @Positive Long doctorId,
        @NotNull @Future LocalDateTime appointmentTime
    ) {}

    @PostMapping
    public ResponseEntity<Map<String, Object>> book(
        @RequestHeader(value = "Authorization", required = false)
        String token,
        @Valid @RequestBody BookingRequest request
    ) {
        String email = auth.requireRole(token, "PATIENT");

        return ResponseEntity.status(201).body(
            appointments.bookAppointment(
                email,
                request.doctorId(),
                request.appointmentTime()
            )
        );
    }

    @GetMapping("/patient")
    public ResponseEntity<List<Map<String, Object>>> patientAppointments(
        @RequestHeader(value = "Authorization", required = false)
        String token
    ) {
        String email = auth.requireRole(token, "PATIENT");

        return ResponseEntity.ok(
            appointments.getPatientAppointments(email)
        );
    }

    @GetMapping("/doctor")
    public ResponseEntity<List<Map<String, Object>>> doctorAppointments(
        @RequestHeader(value = "Authorization", required = false)
        String token,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date
    ) {
        String email = auth.requireRole(token, "DOCTOR");

        return ResponseEntity.ok(
            appointments.getDoctorAppointments(email, date)
        );
    }
}
