package com.project.back_end.services;

import com.project.back_end.models.Doctor;
import com.project.back_end.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DoctorService {

    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final PasswordEncoder encoder;
    private final AuthService auth;

    public DoctorService(
        DoctorRepository doctors,
        AppointmentRepository appointments,
        PasswordEncoder encoder,
        AuthService auth
    ) {
        this.doctors = doctors;
        this.appointments = appointments;
        this.encoder = encoder;
        this.auth = auth;
    }

    public Map<String, Object> toDto(Doctor doctor) {
        return Map.of(
            "id", doctor.getId(),
            "name", doctor.getName(),
            "email", doctor.getEmail(),
            "specialty", doctor.getSpecialty(),
            "phone", doctor.getPhone(),
            "availableTimes", doctor.getAvailableTimes()
                .stream().sorted().toList()
        );
    }

    public List<Map<String, Object>> getAllDoctors() {
        return doctors.findAll().stream()
            .map(this::toDto).toList();
    }

    public List<Map<String, Object>> filterDoctors(
        String name, String specialty, String time
    ) {
        return doctors.findAll().stream()
            .filter(d -> name == null ||
                d.getName().toLowerCase(Locale.ROOT)
                .contains(name.toLowerCase(Locale.ROOT)))
            .filter(d -> specialty == null ||
                specialty.isBlank() ||
                d.getSpecialty().equalsIgnoreCase(specialty))
            .filter(d -> time == null || time.isBlank() ||
                d.getAvailableTimes().contains(time))
            .map(this::toDto)
            .toList();
    }

    public Doctor findDoctor(Long doctorId) {
        return doctors.findById(doctorId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"
            ));
    }

    public List<String> getAvailableSlots(
        Long doctorId, LocalDate date
    ) {
        Doctor doctor = findDoctor(doctorId);

        Set<LocalTime> booked = new HashSet<>();

        appointments
            .findByDoctorIdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThan(
                doctorId,
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay()
            )
            .forEach(a -> booked.add(
                a.getAppointmentTime().toLocalTime()
            ));

        return doctor.getAvailableTimes().stream()
            .filter(slot -> !booked.contains(LocalTime.parse(slot)))
            .filter(slot -> LocalDateTime.of(
                date, LocalTime.parse(slot)
            ).isAfter(LocalDateTime.now()))
            .sorted()
            .toList();
    }

    public Map<String, Object> login(
        String email, String password
    ) {
        return auth.login("DOCTOR", email, password);
    }

    @Transactional
    public Map<String, Object> addDoctor(Doctor doctor) {

        if (doctors.findByEmail(doctor.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email already exists"
            );
        }

        if (doctor.getPassword().length() < 8 ||
            doctor.getPassword().getBytes(
                java.nio.charset.StandardCharsets.UTF_8
            ).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid password length"
            );
        }

        doctor.setId(null);

        if (doctor.getAvailableTimes() == null ||
            doctor.getAvailableTimes().isEmpty()) {
            doctor.setAvailableTimes(new LinkedHashSet<>(
                List.of("09:00", "10:00", "11:00",
                        "14:00", "15:00", "16:00")
            ));
        }

        for (String slot : doctor.getAvailableTimes()) {
            if (slot == null ||
                !slot.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid time slot"
                );
            }
        }

        doctor.setPassword(
            encoder.encode(doctor.getPassword())
        );

        return toDto(doctors.save(doctor));
    }
}
