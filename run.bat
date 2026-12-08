@echo off
REM Change PATH_TO_FX to the lib folder of your JavaFX SDK
set PATH_TO_FX=C:\javafx-sdk-21\lib

if not exist out mkdir out
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls -d out src\*.java
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls -cp out PKMSApp
pause
