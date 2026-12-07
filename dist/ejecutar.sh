#!/usr/bin/env bash
# Ejecuta el sistema desde la carpeta dist.
set -euo pipefail
cd "$(dirname "$0")"
exec java -jar sakila-completo.jar
