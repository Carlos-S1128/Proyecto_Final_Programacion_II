#!/usr/bin/env bash
# Compila el proyecto y genera los JAR (normal y completo).
set -euo pipefail
cd "$(dirname "$0")"

echo "== Compilando fuentes =="
rm -rf build/classes build/fat
mkdir -p build/classes dist
find src/main/java -name "*.java" | sort > build/sources.txt
javac --release 11 -encoding UTF-8 -Xlint:all \
    -cp "lib/h2-2.3.232.jar:lib/mysql-connector-j-9.1.0.jar" \
    -d build/classes @build/sources.txt

echo "== Copiando recursos (scripts SQL y documentación) =="
mkdir -p build/classes/db build/classes/docs
cp db/h2_sakila.sql db/mysql_sakila.sql build/classes/db/
if [ -d docs ]; then
    cp -r docs/img docs/uml build/classes/docs/
    cp docs/*.md docs/*.docx README.md build/classes/docs/ 2>/dev/null || true
fi

echo "== Generando dist/sakila.jar =="
cat > build/MANIFEST.MF <<'MANIFEST'
Manifest-Version: 1.0
Main-Class: com.sakila.App
Class-Path: lib/h2-2.3.232.jar lib/mysql-connector-j-9.1.0.jar
MANIFEST
jar cfm dist/sakila.jar build/MANIFEST.MF -C build/classes .

echo "== Generando dist/sakila-completo.jar (incluye drivers) =="
mkdir -p build/fat
cp -r build/classes/. build/fat/
(
    cd build/fat
    unzip -oq ../../lib/h2-2.3.232.jar
    unzip -oq ../../lib/mysql-connector-j-9.1.0.jar
    rm -f META-INF/*.SF META-INF/*.RSA META-INF/*.DSA
)
cat > build/MANIFEST_COMPLETO.MF <<'MANIFEST'
Manifest-Version: 1.0
Main-Class: com.sakila.App
MANIFEST
jar cfm dist/sakila-completo.jar build/MANIFEST_COMPLETO.MF -C build/fat .

echo "== Listo =="
ls -lh dist/*.jar
