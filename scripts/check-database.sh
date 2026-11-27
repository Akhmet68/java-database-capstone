#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

mkdir -p evidence

sql() {
    docker compose exec -T mysql sh -c \
    'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u "$MYSQL_USER" "$MYSQL_DATABASE" --table'
}

echo "===== Q19: SHOW TABLES ====="

sql <<'SQL' | tee evidence/Q19-show-tables.txt
SHOW TABLES;
SQL

echo "===== Q20: FIVE PATIENTS ====="

sql <<'SQL' | tee evidence/Q20-five-patients.txt
SELECT id, name, email, phone, address
FROM patient
ORDER BY id
LIMIT 5;
SQL

echo "===== Q21: DAILY REPORT ====="

sql <<'SQL' | tee evidence/Q21-daily-report.txt
SET @report_date = (SELECT DATE(MIN(appointment_time)) FROM appointment);
CALL GetDailyAppointmentReportByDoctor(@report_date);
SQL

echo "===== Q22: MONTHLY REPORT ====="

sql <<'SQL' | tee evidence/Q22-monthly-report.txt
SET @report_date = (SELECT DATE(MIN(appointment_time)) FROM appointment);
CALL GetDoctorWithMostPatientsByMonth(
    MONTH(@report_date), YEAR(@report_date)
);
SQL

echo "===== Q23: YEARLY REPORT ====="

sql <<'SQL' | tee evidence/Q23-yearly-report.txt
SET @report_date = (SELECT DATE(MIN(appointment_time)) FROM appointment);
CALL GetDoctorWithMostPatientsByYear(YEAR(@report_date));
SQL

echo "===== DATABASE CHECK PASSED ====="
