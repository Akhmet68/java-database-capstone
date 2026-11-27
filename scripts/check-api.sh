#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

set -a
source .env
set +a

API=http://127.0.0.1:8080/api

mkdir -p evidence

login() {
    ROLE="$1" LOGIN_EMAIL="$2" python3 -c '
import os, json
print(json.dumps({
    "role": os.environ["ROLE"],
    "email": os.environ["LOGIN_EMAIL"],
    "password": os.environ["DEMO_PASSWORD"]
}))
' | curl -fsS \
    -X POST "$API/auth/login" \
    -H 'Content-Type: application/json' \
    --data-binary @- |
    python3 -c 'import sys,json; print(json.load(sys.stdin)["token"])'
}

echo "===== ADMIN LOGIN ====="
ADMIN_TOKEN=$(login ADMIN admin)
echo "ADMIN LOGIN PASSED"

echo "===== DOCTOR LOGIN ====="
DOCTOR_TOKEN=$(login DOCTOR james@example.com)
echo "DOCTOR LOGIN PASSED"

echo "===== PATIENT LOGIN ====="
PATIENT_TOKEN=$(login PATIENT john@example.com)
echo "PATIENT LOGIN PASSED"

echo "===== Q24: ALL DOCTORS ====="

curl -fsS "$API/doctors" |
python3 -m json.tool |
tee evidence/Q24-all-doctors.txt

echo "===== Q25: PATIENT APPOINTMENTS ====="

curl -fsS "$API/appointments/patient" \
    -H "Authorization: Bearer $PATIENT_TOKEN" |
python3 -m json.tool |
tee evidence/Q25-patient-appointments.txt

echo "===== Q26: FILTER DOCTORS ====="

curl -fsS \
"$API/doctors/filter?specialty=Cardiology&time=09%3A00" |
python3 -m json.tool |
tee evidence/Q26-filter-doctors.txt

echo "===== DOCTOR APPOINTMENTS ====="

curl -fsS "$API/appointments/doctor" \
    -H "Authorization: Bearer $DOCTOR_TOKEN" |
python3 -m json.tool

echo "===== DOCTOR AVAILABILITY ====="

DATE=$(date -v+1d +%Y-%m-%d)

curl -fsS "$API/doctors/1/availability/$DATE" \
    -H "Authorization: Bearer $PATIENT_TOKEN" |
python3 -m json.tool

echo "===== UNAUTHORIZED ACCESS TEST ====="

STATUS=$(curl -sS -o /dev/null -w '%{http_code}' \
    "$API/appointments/patient")

test "$STATUS" = "401"
echo "401 PASSED"

echo "===== ROLE PROTECTION TEST ====="

STATUS=$(curl -sS -o /dev/null -w '%{http_code}' \
    "$API/appointments/doctor" \
    -H "Authorization: Bearer $PATIENT_TOKEN")

test "$STATUS" = "403"
echo "403 PASSED"

echo "===== API CHECK PASSED ====="
