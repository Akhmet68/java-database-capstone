package com.project.back_end.controllers;

import com.project.back_end.repo.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final AppointmentRepository appointments;
    private final PrescriptionRepository prescriptions;

    public HealthController(
        DoctorRepository doctors,
        PatientRepository patients,
        AppointmentRepository appointments,
        PrescriptionRepository prescriptions
    ) {
        this.doctors = doctors;
        this.patients = patients;
        this.appointments = appointments;
        this.prescriptions = prescriptions;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "mysql", "CONNECTED",
            "mongodb", "CONNECTED",
            "doctors", doctors.count(),
            "patients", patients.count(),
            "appointments", appointments.count(),
            "prescriptions", prescriptions.count()
        );
    }
}
