from pathlib import Path

base = Path("app/src/main/java/com/project/back_end/models")
base.mkdir(parents=True, exist_ok=True)

imports = """
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.*;
import java.time.*;
"""

def write_model(name, annotations, fields, extra="", custom_imports=None):
    lines = [
        "package com.project.back_end.models;",
        custom_imports if custom_imports is not None else imports,
        annotations,
        f"public class {name} {{",
        ""
    ]

    for field_type, field_name, annotation, default in fields:
        if annotation:
            lines.append("    " + annotation.replace("\n", "\n    "))

        initializer = f" = {default}" if default else ""
        lines.append(
            f"    private {field_type} {field_name}{initializer};"
        )
        lines.append("")

    lines.append(f"    public {name}() {{}}")
    lines.append("")

    for field_type, field_name, _, _ in fields:
        capitalized = field_name[0].upper() + field_name[1:]

        lines.extend([
            f"    public {field_type} get{capitalized}() {{",
            f"        return {field_name};",
            "    }",
            "",
            f"    public void set{capitalized}({field_type} {field_name}) {{",
            f"        this.{field_name} = {field_name};",
            "    }",
            ""
        ])

    if extra:
        lines.append(extra)

    lines.append("}")
    (base / f"{name}.java").write_text("\n".join(lines) + "\n")
    print(f"CREATED: {name}.java")

id_field = (
    "Long", "id",
    "@Id\n@GeneratedValue(strategy = GenerationType.IDENTITY)",
    ""
)

password = (
    "String", "password",
    '@NotBlank\n@Column(nullable = false, length = 255)\n'
    '@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)',
    ""
)

name = (
    "String", "name",
    "@NotBlank\n@Size(max = 100)\n"
    "@Column(nullable = false, length = 100)",
    ""
)

email = (
    "String", "email",
    "@NotBlank\n@Email\n@Size(max = 150)\n"
    "@Column(nullable = false, unique = true, length = 150)",
    ""
)

write_model(
    "Admin",
    '@Entity\n@Table(name = "admin")',
    [
        id_field,
        (
            "String", "username",
            "@NotBlank\n@Size(max = 100)\n"
            "@Column(nullable = false, unique = true, length = 100)",
            ""
        ),
        password
    ]
)

write_model(
    "Doctor",
    '@Entity\n@Table(name = "doctor")',
    [
        id_field,
        name,
        email,
        password,
        (
            "String", "specialty",
            "@NotBlank\n@Size(max = 100)\n"
            "@Column(nullable = false, length = 100)",
            ""
        ),
        (
            "String", "phone",
            '@NotBlank\n@Pattern(regexp = "[0-9+() -]{7,20}")\n'
            "@Column(nullable = false, length = 20)",
            ""
        ),
        (
            "Set<String>", "availableTimes",
            "@ElementCollection(fetch = FetchType.LAZY)\n"
            '@CollectionTable(name = "doctor_available_times", '
            'joinColumns = @JoinColumn(name = "doctor_id"))\n'
            '@Column(name = "available_time", nullable = false, length = 20)',
            "new LinkedHashSet<>()"
        )
    ]
)

write_model(
    "Patient",
    '@Entity\n@Table(name = "patient")',
    [
        id_field,
        name,
        email,
        password,
        (
            "String", "phone",
            '@NotBlank\n@Pattern(regexp = "[0-9+() -]{7,20}")\n'
            "@Column(nullable = false, unique = true, length = 20)",
            ""
        ),
        (
            "String", "address",
            "@NotBlank\n@Size(max = 255)\n@Column(nullable = false)",
            ""
        )
    ]
)

write_model(
    "Appointment",
    '@Entity\n@Table(name = "appointment")',
    [
        id_field,
        (
            "Doctor", "doctor",
            '@NotNull\n@ManyToOne(fetch = FetchType.LAZY, optional = false)\n'
            '@JoinColumn(name = "doctor_id", nullable = false)',
            ""
        ),
        (
            "Patient", "patient",
            '@NotNull\n@ManyToOne(fetch = FetchType.LAZY, optional = false)\n'
            '@JoinColumn(name = "patient_id", nullable = false)',
            ""
        ),
        (
            "LocalDateTime", "appointmentTime",
            '@NotNull\n@Future\n'
            '@Column(name = "appointment_time", nullable = false)',
            ""
        ),
        (
            "String", "status",
            "@NotBlank\n@Column(nullable = false, length = 30)",
            '"SCHEDULED"'
        )
    ],
    extra="""
    @Transient
    public LocalDate getAppointmentDate() {
        return appointmentTime == null
            ? null : appointmentTime.toLocalDate();
    }

    @Transient
    public LocalTime getAppointmentSlot() {
        return appointmentTime == null
            ? null : appointmentTime.toLocalTime();
    }
"""
)

write_model(
    "Prescription",
    '@Document(collection = "prescriptions")',
    [
        ("String", "id", "@Id", ""),
        ("Long", "appointmentId", "@NotNull\n@Positive", ""),
        ("Long", "patientId", "@NotNull\n@Positive", ""),
        ("Long", "doctorId", "@NotNull\n@Positive", ""),
        ("String", "patientName", "@NotBlank\n@Size(max = 100)", ""),
        (
            "List<Medication>", "medications",
            "@NotEmpty\n@Valid",
            "new ArrayList<>()"
        ),
        ("String", "doctorNotes", "@Size(max = 2000)", ""),
        ("Instant", "createdAt", "@NotNull", "Instant.now()")
    ],
    extra="""
    public record Medication(
        @NotBlank String name,
        @NotBlank String dosage,
        @NotBlank String duration
    ) {}
""",
    custom_imports="""
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import java.time.Instant;
"""
)

print("\\nALL FIVE MODELS GENERATED")
