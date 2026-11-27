# Smart Clinic Management System — Database Design

## MySQL Relational Database

### Table: admin

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| username | VARCHAR(100) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |

### Table: doctor

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |
| specialty | VARCHAR(100) | NOT NULL |
| phone | VARCHAR(20) | NOT NULL |

### Table: patient

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |
| phone | VARCHAR(20) | UNIQUE, NOT NULL |
| address | VARCHAR(255) | NOT NULL |

### Table: appointment

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| doctor_id | BIGINT | FOREIGN KEY, NOT NULL |
| patient_id | BIGINT | FOREIGN KEY, NOT NULL |
| appointment_time | DATETIME | NOT NULL |
| status | VARCHAR(30) | NOT NULL |

### Table: doctor_available_times

| Column | Data Type | Constraints |
|---|---|---|
| doctor_id | BIGINT | FOREIGN KEY, NOT NULL |
| available_time | VARCHAR(20) | NOT NULL |

Composite primary key: doctor_id, available_time.

## Relationships

- Doctor 1:N Appointment
- Patient 1:N Appointment
- Doctor 1:N DoctorAvailableTimes
- appointment.doctor_id references doctor.id
- appointment.patient_id references patient.id
- doctor_available_times.doctor_id references doctor.id

## Indexes

- doctor(name)
- doctor(specialty)
- appointment(doctor_id, appointment_time)
- appointment(patient_id, appointment_time)

## Security

Passwords are stored as BCrypt hashes.
Sensitive fields are excluded from JSON responses.

## MongoDB Document Database

### Collection: prescriptions

Example document:

{
  "_id": "ObjectId",
  "appointmentId": 1,
  "patientId": 1,
  "doctorId": 1,
  "patientName": "Demo Patient",
  "medications": [
    {
      "name": "Example medication",
      "dosage": "Demo dosage",
      "duration": "Demo duration"
    }
  ],
  "doctorNotes": "Optional clinical notes",
  "createdAt": "2026-11-28T09:00:00"
}

The flexible document structure supports multiple
medications per prescription.

Doctor notes are optional.

Doctor and patient identifiers reference MySQL records
at the application level.
