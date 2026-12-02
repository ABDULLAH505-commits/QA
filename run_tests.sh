#!/bin/bash
# D4 - single command: compiles the application and the tests, then runs every test with JUnit 5.
# Place this folder's tests/ and this script inside StudentRegistration_student_build/ (next to src/ and data/),
# and put junit-platform-console-standalone.jar in the same folder. Run:  ./run_tests.sh
set -e
JAR=junit-platform-console-standalone.jar
[ -f "$JAR" ] || { echo "Missing $JAR - download it once from junit.org and place it here."; exit 1; }
rm -rf out out-tests
javac -d out src/registration/*.java
javac -cp out:$JAR -d out-tests tests/*.java
java -jar $JAR --class-path out:out-tests --scan-class-path --disable-banner
