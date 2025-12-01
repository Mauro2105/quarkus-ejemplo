# 📚 Documentación del Proyecto

Este directorio contiene toda la documentación técnica y guías del proyecto.

## 📖 Índice de Documentación

### 🏛️ Arquitectura

- **`ARQUITECTURA_HEXAGONAL.md`** - Conceptos generales de Arquitectura Hexagonal
- **`DIAGRAMA_ARQUITECTURA.md`** - Diagramas de la arquitectura del proyecto

### 📘 Guías Completas

- **`GUIA_FIDUCIARIA_COMPLETA.md`** ⭐ **RECOMENDADO**
  - Guía exhaustiva de Arquitectura Hexagonal
  - Caso completo de Fiduciaria
  - Transformación ETL detallada (firstName + lastName → fullCustomerName)
  - Responsabilidades de cada capa
  - Por qué dos mappers
  - Cómo usar y FAQ

- **`BANKING_REACTIVE_VS_BLOCKING.md`** ⭐ **RECOMENDADO**
  - Comparación completa Reactive vs Blocking
  - Visualización de threads
  - Cómo probar con scripts
  - Resultados esperados
  - Mejores prácticas

### 📝 Documentación Legacy

- **`FIDUCIARIA_ARQUITECTURA_HEXAGONAL.md`** - Documentación inicial de Fiduciaria (ver guía completa)
- **`STRATUS_USE_CASE.md`** - Caso de uso de Stratus
- **`TEST_ENDPOINT.md`** - Documentación de testing de endpoints
- **`PREGUNTAS_RESPONDIDAS.md`** - Preguntas frecuentes respondidas
- **`README_DOCUMENTACION.md`** - Documentación adicional del proyecto
- **`RESUMEN_IMPLEMENTACION.md`** - Resumen de implementaciones

## 🎯 Por Dónde Empezar

### Si quieres aprender Arquitectura Hexagonal:
1. Lee `GUIA_FIDUCIARIA_COMPLETA.md`
2. Revisa el código en `src/main/java/org/acme/`
3. Prueba el endpoint: `curl -X POST http://localhost:8080/fiduciary ...`

### Si quieres entender Reactive vs Blocking:
1. Lee `BANKING_REACTIVE_VS_BLOCKING.md`
2. Ejecuta `scripts/test-banking-single.sh`
3. Observa los logs del servidor
4. Ejecuta `scripts/test-banking-load.sh` para ver diferencias de performance

## 📂 Estructura del Proyecto

```
quarkus-ejemplo/
├── docs/              ← Estás aquí (documentación)
├── scripts/           ← Scripts de testing y desarrollo
├── src/
│   ├── main/java/org/acme/
│   │   ├── domain/           ← Lógica de negocio PURA
│   │   ├── application/      ← Casos de uso
│   │   └── infrastructure/   ← Adaptadores (REST, DB, Kafka)
│   └── test/
├── pom.xml
└── README.md
```

## 🔗 Links Útiles

- **Código fuente**: `../src/main/java/org/acme/`
- **Scripts de testing**: `../scripts/`
- **README principal**: `../README.md`

## 📌 Notas

- Los documentos marcados con ⭐ son los más completos y actualizados
- Para ejemplos prácticos, revisa los scripts en `../scripts/`
- Cada implementación (Stratus, Fiduciaria, Banking) sigue el mismo patrón hexagonal
