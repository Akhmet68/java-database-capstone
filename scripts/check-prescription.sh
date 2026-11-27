#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

set -a
source .env
set +a

API=http://127.0.0.1:8080/api

TOKEN=$(python3 -c '
import os,json
print(json.dumps({
    "role": "DOCTOR",
    "email": "james@example.com",
    "password": os.environ["DEMO_PASSWORD"]
}))
' | curl -fsS \
-X POST "$API/auth/login" \
-H 'Content-Type: application/json' \
--data-binary @- |
python3 -c 'import sys,json; print(json.load(sys.stdin)["token"])')

echo "===== DOCTOR LOGIN PASSED ====="

curl -fsS \
-X POST "$API/prescriptions" \
-H "Authorization: Bearer $TOKEN" \
-H 'Content-Type: application/json' \
-d '{
    "appointmentId": 1,
    "medications": [
        {
            "name": "Demo medication",
            "dosage": "Demo dosage",
            "duration": "Demo duration"
        }
    ],
    "doctorNotes": "Educational API test"
}' | python3 -m json.tool

echo "===== HEALTH CHECK ====="

curl -fsS "$API/health" | python3 -m json.tool

echo "===== PRESCRIPTION CHECK PASSED ====="
