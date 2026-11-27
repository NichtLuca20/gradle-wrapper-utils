@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.5.1
set PATH=%JAVA_HOME%\bin;%PATH%
echo Building with Java 25...
call gradlew.bat build --no-daemon
if %ERRORLEVEL% == 0 (
    echo.
    echo BUILD SUCCESSFUL
    echo JAR: build\libs\randymc-enchant-search-2.15.0.jar
) else (
    echo BUILD FAILED
)
