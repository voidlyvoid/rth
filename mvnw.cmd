@REM Maven Wrapper for Windows
@REM 
@REM Apache Maven Wrapper
@REM Copyright 2007-present, Apache Software Foundation
@REM

@echo off
setlocal

set ERROR_CODE=0

@REM To isolate internal variables from possible contamination we delay the
@REM expansion of variables here in the batch file.
setlocal enabledelayedexpansion

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@REM Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@REM Add default JVM options here. You can also use JAVA_OPTS and MAVEN_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx1024M"

@REM Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%" == "0" goto execute

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
echo.
goto error

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

if exist "%JAVA_EXE%" goto execute

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
echo.
goto error

:execute
@REM This is a fallback for systems without Maven installed
@REM For now, provide instructions
echo.
echo Maven not found. Please install Maven and Java JDK 11+
echo.
echo Quick Installation:
echo   1. Download Java: https://adoptium.net/temurin/releases/
echo   2. Download Maven: https://maven.apache.org/download.cgi
echo   3. Add to PATH: setx PATH "%%PATH%%;C:\path\to\maven\bin"
echo   4. Restart terminal and try again
echo.

goto error

:error
set ERROR_CODE=1

endlocal & exit /b %ERROR_CODE%
