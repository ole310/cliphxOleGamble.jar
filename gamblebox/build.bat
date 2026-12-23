@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo BUILD FEHLGESCHLAGEN - bitte die Fehlermeldung kopieren) else (echo FERTIG - die Mod liegt in build\libs\gamblebox-1.0.0.jar)
pause
