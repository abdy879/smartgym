@echo off
echo Setting up MuscleForge Gym Management System...

REM Check if Java is available
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install JDK 17+ from https://adoptium.net/
    pause
    exit /b 1
)

REM Prefer installed ZuluFX JDK (includes JavaFX modules)
set "ZULU_JAVA=C:\Program Files\Zulu\zulu-18\bin\java.exe"
set "ZULU_JAVAC=C:\Program Files\Zulu\zulu-18\bin\javac.exe"

if exist "%ZULU_JAVA%" (
    set "JAVA_CMD=%ZULU_JAVA%"
    set "JAVAC_CMD=%ZULU_JAVAC%"
) else (
    set "JAVA_CMD=java"
    set "JAVAC_CMD=javac"
)

REM External JavaFX SDK fallback (only used if present)
set "JAVAFX_PATH=C:\javafx-sdk-21.0.10\lib"

REM Set classpath
set "CLASSPATH=lib\mssql-jdbc-13.4.0.jre11.jar;src"
set "SOURCES_FILE=%TEMP%\muscleforge_sources.txt"

REM Compile the project
echo Compiling project...
dir /s /B src\*.java > "%SOURCES_FILE%"
if exist "%JAVAFX_PATH%" (
    "%JAVAC_CMD%" --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CLASSPATH%" @"%SOURCES_FILE%"
) else (
    "%JAVAC_CMD%" --add-modules javafx.controls,javafx.fxml -cp "%CLASSPATH%" @"%SOURCES_FILE%"
)

if errorlevel 1 (
    del /q "%SOURCES_FILE%" >nul 2>&1
    echo Compilation failed!
    pause
    exit /b 1
)

del /q "%SOURCES_FILE%" >nul 2>&1

echo Compilation successful!

REM Run the application
echo Starting MuscleForge Application...
if exist "%JAVAFX_PATH%" (
    "%JAVA_CMD%" --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CLASSPATH%" MainApp
) else (
    "%JAVA_CMD%" --add-modules javafx.controls,javafx.fxml -cp "%CLASSPATH%" MainApp
)

pause
