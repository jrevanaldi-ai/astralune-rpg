@ECHO OFF
SET DIRNAME=%~dp0
SET WRAPPER_JAR=%DIRNAME%gradle\wrapper\gradle-wrapper.jar

IF NOT EXIST "%WRAPPER_JAR%" (
  ECHO Missing gradle-wrapper.jar at %WRAPPER_JAR%
  EXIT /B 1
)

java -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
