@echo off
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -cp ".;lib/gson-2.10.1.jar" AppointmentSystemGUI
pause
