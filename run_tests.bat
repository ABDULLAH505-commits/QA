@echo off
REM D4 - single command for Windows. Place tests\ and this file inside StudentRegistration_student_build\ next to src\ and data\,
REM and put junit-platform-console-standalone.jar in the same folder. Run: run_tests.bat
if not exist junit-platform-console-standalone.jar (
  echo Missing junit-platform-console-standalone.jar - download it once from junit.org and place it here.
  exit /b 1
)
rmdir /s /q out out-tests 2>nul
javac -d out src\registration\*.java || exit /b 1
javac -cp "out;junit-platform-console-standalone.jar" -d out-tests tests\*.java || exit /b 1
java -jar junit-platform-console-standalone.jar --class-path "out;out-tests" --scan-class-path --disable-banner
