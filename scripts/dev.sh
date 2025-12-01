#!/bin/bash

# Obtener el directorio del proyecto (un nivel arriba del script)
PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"

# Ir al directorio del proyecto
cd "$PROJECT_DIR"

# Cargar variables de entorno desde .env
set -o allexport
source .env
set +o allexport

# Ejecutar Quarkus en modo desarrollo
./mvnw quarkus:dev

# Uso: ./scripts/dev.sh o scripts/dev.sh