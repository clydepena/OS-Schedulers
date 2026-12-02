@echo off
rem ============================================================================
rem  Builds out\SchedulingSimulator.jar with plain javac and jar (no Gradle).
rem  Usage: build.bat        Requires a JDK (8 or later).
rem  Uses the JDK in JAVA_HOME if set, otherwise javac/jar on the PATH.
rem ============================================================================
setlocal

set "MAIN_CLASS=Main"
set "CLASSES_DIR=build\javac"
set "SOURCES_FILE=build\sources.txt"
set "JAR_FILE=out\SchedulingSimulator.jar"

rem Run from the project root, wherever the script is called from.
cd /d "%~dp0"

if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAR=%JAVA_HOME%\bin\jar.exe"
) else (
    set "JAVAC=javac"
    set "JAR=jar"
)

set "EXIT_CODE=1"

call "%JAVAC%" -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: javac not found. Install a JDK, or set JAVA_HOME to a JDK folder.
    goto :finish
)

rem Detect the JDK version: JDK 8 prints "javac 1.8.0_xxx", newer JDKs print "javac 17.0.x" etc.
for /f "tokens=2" %%v in ('call "%JAVAC%" -version 2^>^&1') do set "JAVAC_VERSION=%%v"

rem JDK 9+ compiles for Java 8 with --release 8. JDK 8 already produces Java 8 classes.
set "RELEASE_FLAGS=--release 8 -Xlint:-options"
if "%JAVAC_VERSION:~0,2%"=="1." set "RELEASE_FLAGS="

echo Using javac %JAVAC_VERSION%

rem Start from a clean classes folder so deleted source files don't leave old classes behind.
if exist "%CLASSES_DIR%" rmdir /s /q "%CLASSES_DIR%"
mkdir "%CLASSES_DIR%"
if not exist out mkdir out

rem List every .java file under src\ in an argument file, so classes that nothing
rem references yet (e.g. a new algorithm) are still compiled - same as Gradle.
if exist "%SOURCES_FILE%" del "%SOURCES_FILE%"
for /r "src" %%f in (*.java) do call :addSource "%%f"
if not exist "%SOURCES_FILE%" (
    echo ERROR: no .java files found under src\.
    goto :finish
)

echo Compiling...
call "%JAVAC%" %RELEASE_FLAGS% -encoding UTF-8 -d "%CLASSES_DIR%" @%SOURCES_FILE%
if errorlevel 1 (
    echo.
    echo BUILD FAILED: see the compilation errors above.
    goto :finish
)

rem Copy resources next to the compiled classes, leaving out .gitkeep (it only keeps
rem the empty folder in git). robocopy exit codes 0-7 mean success, 8+ mean failure.
if exist "resources\" (
    robocopy "resources" "%CLASSES_DIR%" /e /xf .gitkeep /nfl /ndl /njh /njs /np >nul
    if errorlevel 8 (
        echo.
        echo BUILD FAILED: could not copy the resources folder.
        goto :finish
    )
)

echo Packaging...
call "%JAR%" cfe "%JAR_FILE%" %MAIN_CLASS% -C "%CLASSES_DIR%" .
if errorlevel 1 (
    echo.
    echo BUILD FAILED: could not create %JAR_FILE%.
    goto :finish
)

echo.
echo BUILD SUCCESSFUL: %JAR_FILE%
echo Run it with: java -jar %JAR_FILE%
set "EXIT_CODE=0"

:finish
rem Keep the window open when started by double-click. Explorer starts scripts as
rem  cmd.exe /c ""...\build.bat" "  (ending in space + quote); terminals do not.
setlocal EnableDelayedExpansion
set "LAUNCH_TAIL=!cmdcmdline:~-2!"
set LAUNCH_TAIL=!LAUNCH_TAIL:"=Q!
if "!LAUNCH_TAIL!"==" Q" (
    echo.
    pause
)
endlocal & exit /b %EXIT_CODE%

rem Appends one source path to the argument file: quoted (paths may contain spaces)
rem and with forward slashes (javac treats backslashes in quotes as escapes).
:addSource
set "SOURCE_PATH=%~1"
set "SOURCE_PATH=%SOURCE_PATH:\=/%"
>>"%SOURCES_FILE%" echo "%SOURCE_PATH%"
exit /b
