@echo off
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
echo Iniciando Spring Boot con Java 21...
mvnw.cmd spring-boot:run
pause
