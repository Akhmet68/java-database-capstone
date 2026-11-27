package com.project.back_end.services;

import com.project.back_end.models.*;
import com.project.back_end.repo.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AppointmentService {

    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final DoctorService doctorService;

    public AppointmentService(
        AppointmentRepository appointments,
        DoctorRepository doctors,
        PatientRepository patients,
        DoctorService doctorService
    ) {
        this.appointments = appointments;
        this.doctors = doctors;
        this.patients = patients;
        this.doctorService = doctorService;
    }

    public Map<String, Object> toDto(Appointment appointment) {
        return Map.of(
            "id", appointment.getId(),
            "doctorId", appointment.getDoctor().getId(),
            "doctorName", appointment.getDoctor().getName(),
            "patientId", appointment.getPatient().getId(),
            "patientName", appointment.getPatient().getName(),
            "appointmentTime", appointment.getAppointmentTime(),
            "status", appointment.getStatus()
        );
    }

    @Transactional
    public Map<String, Object> bookAppointment(
        String patientEmail,
        Long doctorId,
        LocalDateTime appointmentTime
    ) {
        Doctor doctor = doctorService.findDoctor(doctorId);

        Patient patient = patients.findByEmail(patientEmail)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"
            ));

        if (appointmentTime == null ||
            !appointmentTime.isAfter(LocalDateTime.now()) ||
            appointmentTime.getSecond() != 0 ||
            appointmentTime.getNano() != 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid appointment time"
            );
        }

        String slot = appointmentTime.format(
            DateTimeFormatter.ofPattern("HH:mm")
        );

        if (!doctorService.getAvailableSlots(
            doctorId, appointmentTime.toLocalDate()
        ).contains(slot)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Time slot unavailable"
            );
        }

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus("SCHEDULED");

        try {
            return toDto(appointments.saveAndFlush(appointment));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Appointment conflict"
            );
        }
    }

    public List<Map<String, Object>> getAppointmentsByDoctor(
        Long doctorId, LocalDate date
    ) {
        return appointments
            .findByDoctorIdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThan(
                doctorId,
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay()
            )
            .stream().map(this::toDto).toList();
    }

    public List<Map<String, Object>> getDoctorAppointments(
        String email, LocalDate date
    ) {
        Doctor doctor = doctors.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"
            ));

        if (date != null) {
            return getAppointmentsByDoctor(doctor.getId(), date);
        }

        return appointments
            .findByDoctorIdOrderByAppointmentTimeAsc(doctor.getId())
            .stream().map(this::toDto).toList();
    }

    public List<Map<String, Object>> getPatientAppointments(
        String email
    ) {
        Patient patient = patients.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"
            ));

        return appointments
            .findByPatientIdOrderByAppointmentTimeAsc(patient.getId())
            .stream().map(this::toDto).toList();
    }
}
