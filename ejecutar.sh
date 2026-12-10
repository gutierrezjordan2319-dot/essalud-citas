#!/bin/bash
# Compila y ejecuta la aplicacion (Linux / macOS)
cd "$(dirname "$0")"
JAR="lib/mysql-connector-j-8.4.0.jar"
if [ ! -f "$JAR" ]; then
  echo "Falta $JAR"
  echo "Descargalo de: https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar"
  exit 1
fi
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src/main/java src/main/java/pe/edu/utp/essalud/Main.java || exit 1
java -cp "out:lib/*" pe.edu.utp.essalud.Main
