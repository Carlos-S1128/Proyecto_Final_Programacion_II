#!/usr/bin/env bash
# Ejecuta el proyecto desde el código fuente (compila si hace falta).
set -euo pipefail
cd "$(dirname "$0")"
if [ ! -f build/classes/com/sakila/App.class ]; then
    ./build.sh
fi
exec java -cp "build/classes:lib/*" com.sakila.App
