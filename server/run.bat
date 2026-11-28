@echo off
REM Forge requires a configured set of both JVM and program arguments.
REM Add custom JVM arguments to the user_jvm_args.txt
REM Add custom program arguments {such as nogui} to this file in the next line before the %* or
REM  pass them to this script directly
setlocal
cd /d "%~dp0"
set "TLDB_JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "TLDB_JAVA=%JAVA_HOME%\bin\java.exe"
if exist "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" set "TLDB_JAVA=C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
"%TLDB_JAVA%" @user_jvm_args.txt @libraries/net/neoforged/neoforge/21.1.259/win_args.txt nogui %*
pause
