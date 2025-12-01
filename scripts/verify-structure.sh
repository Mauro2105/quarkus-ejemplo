#!/bin/bash

# 🔍 Script de verificación de organización del proyecto

echo "🔍 =============================================="
echo "🔍 VERIFICACIÓN DE ORGANIZACIÓN DEL PROYECTO"
echo "🔍 =============================================="
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Función para verificar
check_exists() {
    if [ -e "$1" ]; then
        echo -e "${GREEN}✓${NC} $1"
        return 0
    else
        echo -e "${RED}✗${NC} $1 (FALTA)"
        return 1
    fi
}

echo "📁 Verificando estructura de directorios..."
echo ""
check_exists "docs"
check_exists "scripts"
check_exists "src"
echo ""

echo "📚 Verificando documentación en docs/..."
echo ""
check_exists "docs/README.md"
check_exists "docs/GUIA_FIDUCIARIA_COMPLETA.md"
check_exists "docs/BANKING_REACTIVE_VS_BLOCKING.md"
check_exists "docs/ARQUITECTURA_HEXAGONAL.md"
check_exists "docs/FIDUCIARIA_ARQUITECTURA_HEXAGONAL.md"
check_exists "docs/STRATUS_USE_CASE.md"
echo ""

echo "🧪 Verificando scripts en scripts/..."
echo ""
check_exists "scripts/README.md"
check_exists "scripts/dev.sh"
check_exists "scripts/test-banking-single.sh"
check_exists "scripts/test-banking-load.sh"
check_exists "scripts/test-stratus-api.sh"
check_exists "scripts/test-fiduciary-api.sh"
echo ""

echo "🔑 Verificando permisos de ejecución..."
echo ""
for script in scripts/*.sh; do
    if [ -x "$script" ]; then
        echo -e "${GREEN}✓${NC} $script (ejecutable)"
    else
        echo -e "${RED}✗${NC} $script (no ejecutable)"
    fi
done
echo ""

echo "🧹 Verificando limpieza de raíz..."
echo ""

# Lista de archivos que NO deberían estar en la raíz
unwanted=("test-banking-single.sh" "test-banking-load.sh" "dev.sh" "test-stratus-api.sh" "ARQUITECTURA_HEXAGONAL.md" "BANKING_REACTIVE_VS_BLOCKING.md")

all_clean=true
for file in "${unwanted[@]}"; do
    if [ -e "$file" ]; then
        echo -e "${RED}✗${NC} $file (debería estar en scripts/ o docs/)"
        all_clean=false
    fi
done

if $all_clean; then
    echo -e "${GREEN}✓${NC} Raíz del proyecto está limpia"
fi
echo ""

echo "📋 Archivos en raíz del proyecto:"
ls -1 | grep -v '^\..*' | head -20
echo ""

echo "✅ =============================================="
echo "✅ VERIFICACIÓN COMPLETADA"
echo "✅ =============================================="
