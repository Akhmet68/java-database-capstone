#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"

set -a
source .env
set +a

docker compose up -d --wait

exec mvn -B -ntp -f app/pom.xml spring-boot:run
