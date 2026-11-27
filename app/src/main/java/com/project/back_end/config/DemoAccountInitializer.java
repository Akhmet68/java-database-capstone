package com.project.back_end.config;

import com.project.back_end.repo.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoAccountInitializer
        implements CommandLineRunner {

    private final AdminRepository admins;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final PasswordEncoder encoder;

    @Value("${DEMO_PASSWORD:}")
    private String demoPassword;

    public DemoAccountInitializer(
        AdminRepository admins,
        DoctorRepository doctors,
        PatientRepository patients,
        PasswordEncoder encoder
    ) {
        this.admins = admins;
        this.doctors = doctors;
        this.patients = patients;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        if (demoPassword.isBlank()) {
            return;
        }

        admins.findAll().forEach(admin -> {
            if ("ACCOUNT_NOT_INITIALIZED"
                    .equals(admin.getPassword())) {
                admin.setPassword(
                    encoder.encode(demoPassword)
                );
                admins.save(admin);
            }
        });

        doctors.findAll().forEach(doctor -> {
            if ("ACCOUNT_NOT_INITIALIZED"
                    .equals(doctor.getPassword())) {
                doctor.setPassword(
                    encoder.encode(demoPassword)
                );
                doctors.save(doctor);
            }
        });

        patients.findAll().forEach(patient -> {
            if ("ACCOUNT_NOT_INITIALIZED"
                    .equals(patient.getPassword())) {
                patient.setPassword(
                    encoder.encode(demoPassword)
                );
                patients.save(patient);
            }
        });

        System.out.println("DEMO ACCOUNTS READY");
    }
}
