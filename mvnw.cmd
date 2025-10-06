@ECHO OFF
SETLOCAL
SET WRAPPER_DIR=%~dp0\.mvn\wrapper
SET WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar
SET WRAPPER_PROPS=%WRAPPER_DIR%\maven-wrapper.properties

IF NOT EXIST "%WRAPPER_JAR%" (
  FOR /F "tokens=1,* delims==" %%A IN (%WRAPPER_PROPS%) DO (
    IF /I "%%A"=="wrapperUrl" SET JAR_URL=%%B
  )
  IF "%JAR_URL%"=="" SET JAR_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar
  IF NOT EXIST "%WRAPPER_DIR%" MKDIR "%WRAPPER_DIR%"
  ECHO Downloading Maven Wrapper jar from %JAR_URL% 1>&2
  powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object System.Net.WebClient).DownloadFile('%JAR_URL%', '%WRAPPER_JAR%')"
  IF ERRORLEVEL 1 (
    ECHO Failed to download Maven Wrapper. Ensure PowerShell is available and internet access. 1>&2
    EXIT /B 1
  )
)

SET JAVA_EXEC=%JAVA_HOME%\bin\java.exe
IF "%JAVA_HOME%"=="" SET JAVA_EXEC=java
"%JAVA_EXEC%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
ENDLOCAL

