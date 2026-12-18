
@echo off
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot
set JAVA_TOOL_OPTIONS=
set JDK_JAVA_OPTIONS=
set _JAVA_OPTIONS=

"%JAVA_HOME%\bin\javac.exe" %*

if errorlevel 1 (
    echo.
    echo Compilation failed!
    pause
    exit /b
)

echo.
echo Compilation successful!
echo.

set /p MAINCLASS=Enter the main class name (without .java): 

"%JAVA_HOME%\bin\java.exe" %MAINCLASS%

pause
