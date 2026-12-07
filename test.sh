#!/usr/bin/env bash
# Ejecuta la prueba de humo completa sobre una base H2 en memoria.
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -f build/classes/com/sakila/App.class ]; then
    ./build.sh >/dev/null
fi

echo "== Compilando pruebas =="
rm -rf build/test-classes
mkdir -p build/test-classes
javac --release 11 -encoding UTF-8 \
    -cp "build/classes:lib/h2-2.3.232.jar" \
    -d build/test-classes src/test/java/com/sakila/PruebaSistema.java

echo "== Ejecutando pruebas =="
java -Ddb.url="jdbc:h2:mem:prueba;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1" \
     -Ddb.motor=h2 -Ddb.usuario=sa -Ddb.clave= -Ddb.inicializar=true \
     -Ddb.script=db/h2_sakila.sql \
     -cp "build/classes:build/test-classes:lib/*" com.sakila.PruebaSistema
