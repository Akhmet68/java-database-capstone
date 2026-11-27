USE smart_clinic;

DELIMITER $$

DROP PROCEDURE IF EXISTS GetDailyAppointmentReportByDoctor$$

CREATE PROCEDURE GetDailyAppointmentReportByDoctor(
    IN report_date DATE
)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        d.specialty,
        COUNT(a.id) AS total_appointments
    FROM appointment a
    INNER JOIN doctor d ON d.id = a.doctor_id
    WHERE DATE(a.appointment_time) = report_date
    GROUP BY d.id, d.name, d.specialty
    ORDER BY total_appointments DESC, d.id;
END$$

DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByMonth$$

CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(
    IN input_month INT,
    IN input_year INT
)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        COUNT(DISTINCT a.patient_id) AS total_patients
    FROM appointment a
    INNER JOIN doctor d ON d.id = a.doctor_id
    WHERE MONTH(a.appointment_time) = input_month
      AND YEAR(a.appointment_time) = input_year
    GROUP BY d.id, d.name
    ORDER BY total_patients DESC, d.id
    LIMIT 1;
END$$

DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByYear$$

CREATE PROCEDURE GetDoctorWithMostPatientsByYear(
    IN input_year INT
)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        COUNT(DISTINCT a.patient_id) AS total_patients
    FROM appointment a
    INNER JOIN doctor d ON d.id = a.doctor_id
    WHERE YEAR(a.appointment_time) = input_year
    GROUP BY d.id, d.name
    ORDER BY total_patients DESC, d.id
    LIMIT 1;
END$$

DELIMITER ;
