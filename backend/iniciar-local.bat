@echo off
rem Levanta los dos microservicios con la base local H2 (perfil "local"), cada uno en su ventana.
cd /d "%~dp0"
start "ms-usuarios 8081" /d ms-usuarios cmd /k .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
start "ms-accesos 8080" /d ms-accesos cmd /k .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
