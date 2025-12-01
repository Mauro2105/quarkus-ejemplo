#!/bin/bash

# 🎯 Script de demostración rápida del proyecto

echo "🎯 =============================================="
echo "🎯 DEMOSTRACIÓN RÁPIDA - Quarkus Ejemplo"
echo "🎯 =============================================="
echo ""

# Colores
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}📚 Estructura del Proyecto${NC}"
echo ""
echo "Este proyecto demuestra:"
echo "  ✅ Arquitectura Hexagonal (Domain, Application, Infrastructure)"
echo "  ✅ Programación Reactiva vs Bloqueante"
echo "  ✅ Transformaciones ETL"
echo "  ✅ Integración con Kafka"
echo ""

echo -e "${BLUE}📖 Documentación Disponible${NC}"
echo ""
echo "  docs/GUIA_FIDUCIARIA_COMPLETA.md      ⭐ Arquitectura Hexagonal"
echo "  docs/BANKING_REACTIVE_VS_BLOCKING.md  ⭐ Reactive vs Blocking"
echo "  docs/README.md                          Índice completo"
echo ""

echo -e "${BLUE}🧪 Scripts Disponibles${NC}"
echo ""
echo "  scripts/dev.sh                         Iniciar en desarrollo"
echo "  scripts/test-banking-single.sh         Test Banking individual"
echo "  scripts/test-banking-load.sh           Test Banking bajo carga"
echo "  scripts/test-fiduciary-api.sh          Test Fiduciaria"
echo "  scripts/verify-structure.sh            Verificar organización"
echo ""

echo -e "${YELLOW}💡 Para empezar:${NC}"
echo ""
echo "  1. Leer documentación:"
echo "     cat docs/GUIA_FIDUCIARIA_COMPLETA.md"
echo ""
echo "  2. Iniciar aplicación:"
echo "     ./scripts/dev.sh"
echo ""
echo "  3. En otra terminal, probar endpoints:"
echo "     ./scripts/test-banking-single.sh"
echo ""

echo -e "${GREEN}✅ Todo organizado y listo para usar!${NC}"
echo ""
