@echo off
if not exist bin mkdir bin
echo Compiling BookMyStay...
javac -d bin src/com/bookmystay/models/*.java src/com/bookmystay/services/*.java src/com/bookmystay/Main.java
if %errorlevel% neq 0 (
    echo Compilation failed.
    exit /b %errorlevel%
)
echo Running BookMyStay CLI...
java -cp bin com.bookmystay.Main
