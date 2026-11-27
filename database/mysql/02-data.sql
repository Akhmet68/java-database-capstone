USE smart_clinic;

INSERT INTO admin (id, username, password) VALUES
(1, 'admin', 'ACCOUNT_NOT_INITIALIZED');

INSERT INTO doctor
(id, name, email, password, specialty, phone)
VALUES
(1, 'Dr. James Wilson', 'james@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'Cardiology', '7000000001'),

(2, 'Dr. Sarah Johnson', 'sarah@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'Dermatology', '7000000002'),

(3, 'Dr. Michael Brown', 'michael@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'Neurology', '7000000003'),

(4, 'Dr. Emily Davis', 'emily@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'Pediatrics', '7000000004'),

(5, 'Dr. Robert Miller', 'robert@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'Cardiology', '7000000005'),

(6, 'Dr. Olivia Taylor', 'olivia@example.com',
 'ACCOUNT_NOT_INITIALIZED', 'General Medicine', '7000000006');

INSERT INTO patient
(id, name, email, password, phone, address)
VALUES
(1, 'John Smith', 'john@example.com',
 'ACCOUNT_NOT_INITIALIZED', '7100000001', 'Demo Address 1'),

(2, 'Emma Williams', 'emma@example.com',
 'ACCOUNT_NOT_INITIALIZED', '7100000002', 'Demo Address 2'),

(3, 'Daniel Anderson', 'daniel@example.com',
 'ACCOUNT_NOT_INITIALIZED', '7100000003', 'Demo Address 3'),

(4, 'Sophia Thomas', 'sophia@example.com',
 'ACCOUNT_NOT_INITIALIZED', '7100000004', 'Demo Address 4'),

(5, 'Alexander Moore', 'alex@example.com',
 'ACCOUNT_NOT_INITIALIZED', '7100000005', 'Demo Address 5');

INSERT INTO doctor_available_times
(doctor_id, available_time)
SELECT d.id, t.slot
FROM doctor d
CROSS JOIN (
    SELECT '09:00' AS slot
    UNION ALL SELECT '10:00'
    UNION ALL SELECT '11:00'
    UNION ALL SELECT '14:00'
    UNION ALL SELECT '15:00'
    UNION ALL SELECT '16:00'
) t;

SET @report_day = DATE_ADD(CURDATE(), INTERVAL 1 DAY);

INSERT INTO appointment
(doctor_id, patient_id, appointment_time, status)
VALUES
(1, 1, TIMESTAMP(@report_day, '09:00:00'), 'SCHEDULED'),
(1, 2, TIMESTAMP(@report_day, '10:00:00'), 'SCHEDULED'),
(1, 3, TIMESTAMP(@report_day, '11:00:00'), 'SCHEDULED'),
(1, 4, TIMESTAMP(@report_day, '14:00:00'), 'SCHEDULED'),
(2, 1, TIMESTAMP(@report_day, '09:00:00'), 'SCHEDULED'),
(2, 5, TIMESTAMP(@report_day, '11:00:00'), 'SCHEDULED'),
(3, 2, TIMESTAMP(@report_day, '10:00:00'), 'SCHEDULED'),
(4, 3, TIMESTAMP(@report_day, '14:00:00'), 'SCHEDULED'),
(5, 4, TIMESTAMP(@report_day, '15:00:00'), 'SCHEDULED'),
(6, 5, TIMESTAMP(@report_day, '16:00:00'), 'SCHEDULED');
