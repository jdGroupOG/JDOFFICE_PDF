@echo off
REM Gradle wrapper script for Windows

SET DIRNAME=%~dp0
SET WRAPPER_JAR=%DIRNAME%gradle\wrapper\gradle-wrapper.jar
SET WRAPPER_PROPERTIES=%DIRNAME%gradle\wrapper\gradle-wrapper.properties

IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO ERROR: Wrapper JAR file not found: %WRAPPER_JAR%
    EXIT /B 1
)

IF NOT EXIST "%WRAPPER_PROPERTIES%" (
    ECHO ERROR: Wrapper properties file not found: %WRAPPER_PROPERTIES%
    EXIT /B 1
)

SET JAVA_HOME=%JAVA_HOME%
IF NOT DEFINED JAVA_HOME (
    ECHO ERROR: JAVA_HOME is not set. Please set it to your JDK installation directory.
    EXIT /B 1
)

SET PATH=%JAVA_HOME%\bin;%PATH%

java -jar "%WRAPPER_JAR%" %*
EXIT /B %ERRORLEVEL%