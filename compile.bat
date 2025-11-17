@echo off
echo ========================================
echo FORCAGE JAVA 17 et MAVEN WRAPPER
echo ========================================

REM Forcer Java 17
set JAVA_HOME=C:\Users\nabi2\.jdks\corretto-17.0.17

echo Java version utilisee:
java -version

echo.
echo Execution Maven Wrapper...
call mvnw.cmd clean compile

if %ERRORLEVEL% EQU 0 (
    echo ✅ COMPILATION REUSSIE avec Java 17 !
) else (
    echo ❌ ERREUR lors de la compilation
)

pause
