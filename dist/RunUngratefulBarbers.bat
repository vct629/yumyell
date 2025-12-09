@echo off 
setlocal 
chcp 65001 >nul 
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 
java -Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8 -jar "%~dp0UngratefulBarbers.jar" %* 
pause 
