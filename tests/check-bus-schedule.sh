#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$classes" \
    app/src/main/java/pl/schoolflow/BusSchedule.java
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$classes" -d "$classes" \
    tests/BusScheduleTest.java
java -cp "$classes" pl.schoolflow.BusScheduleTest
