@echo off
chcp 65001 >nul
title EsSalud Citas - Compilar y ejecutar
cd /d "%~dp0"

if not exist "lib\mysql-connector-j-8.4.0.jar" (
  echo.
  echo [ERROR] Falta el conector de MySQL en la carpeta lib\
  echo Descarguelo de: https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar
  echo y copielo dentro de la carpeta "lib" de este proyecto. Luego vuelva a ejecutar este archivo.
  echo.
  pause
  exit /b 1
)

if not exist out mkdir out
echo Compilando...
javac -encoding UTF-8 -cp "lib\*" -d out -sourcepath src\main\java src\main\java\pe\edu\utp\essalud\Main.java
if errorlevel 1 (
  echo.
  echo [ERROR] No se pudo compilar. Verifique que tiene instalado el JDK 17 o superior ^(javac -version^).
  pause
  exit /b 1
)

echo Iniciando la aplicacion...
java -cp "out;lib\*" pe.edu.utp.essalud.Main
pause
