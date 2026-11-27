package com.project.back_end.controllers;

import com.project.back_end.models.*;
import com.project.back_end.repo.*;
import com.project.back_end.services.AuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionRepository prescriptions;
    private final AppointmentRepository appointments;
    private final AuthService auth;

    public PrescriptionController(
        PrescriptionRepository prescriptions,
        AppointmentRepository appointments,
        AuthService auth
    ) {
        this.prescriptions = prescriptions;
        this.appointments = appointments;
        this.auth = auth;
    }

    public record PrescriptionRequest(
        @NotNull @Positive Long appointmentId,
        @NotEmpty List<Prescription.@NotNull @Valid Medication> medications,
        @Size(max = 2000) String doctorNotes
    ) {}

    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> savePrescription(
        @RequestHeader(value = "Authorization", required = false)
        String token,
        @Valid @RequestBody PrescriptionRequest request
    ) {
        String email = auth.requireRole(token, "DOCTOR");

        Appointment appointment = appointments
            .findById(request.appointmentId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Appointment not found"
            ));

        if (!appointment.getDoctor().getEmail().equals(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
        }

        Prescription prescription = new Prescription();

        prescription.setAppointmentId(appointment.getId());
        prescription.setDoctorId(appointment.getDoctor().getId());
        prescription.setPatientId(appointment.getPatient().getId());
        prescription.setPatientName(appointment.getPatient().getName());
        prescription.setMedications(request.medications());
        prescription.setDoctorNotes(request.doctorNotes());
        prescription.setCreatedAt(Instant.now());

        Prescription saved = prescriptions.save(prescription);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of(
                "success", true,
                "message", "Prescription saved successfully",
                "id", saved.getId()
            ));
    }
}
