@echo off
if not exist bin mkdir bin
echo Compiling Test Harness...
javac -d bin src/com/bookmystay/models/*.java src/com/bookmystay/services/*.java src/com/bookmystay/TestRunner.java
if %errorlevel% neq 0 (
    echo Compilation failed.
    exit /b %errorlevel%
)
echo Running Test Suite...
java -cp bin com.bookmystay.TestRunner
