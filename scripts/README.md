# 🧪 Scripts de Testing y Desarrollo

Este directorio contiene scripts para desarrollo y testing del proyecto.

## 📁 Contenido

### Scripts de Desarrollo

- **`dev.sh`** - Inicia Quarkus en modo desarrollo cargando variables de entorno
  ```bash
  ./scripts/dev.sh
  # o desde la raíz del proyecto
  scripts/dev.sh
  ```

### Scripts de Testing - Banking

- **`test-banking-single.sh`** - Prueba individual para ver comportamiento de threads
  ```bash
  ./scripts/test-banking-single.sh
  ```
  - Envía 1 request a `/banking/reactive`
  - Envía 1 request a `/banking/blocking`
  - Muestra respuesta con metadata de threads

- **`test-banking-load.sh`** - Prueba de carga para comparar performance
  ```bash
  ./scripts/test-banking-load.sh
  ```
  - Envía 10 requests concurrentes a cada endpoint
  - Mide tiempos totales
  - Compara resultados REACTIVE vs BLOCKING

### Scripts de Testing - Otras APIs

- **`test-jackson.sh`** - Prueba de serialización Jackson
- **`test-simple.sh`** - Prueba simple del API
- **`test-stratus-api.sh`** - Prueba del API de Stratus

### Archivos de Datos

- **`test-payload.json`** - Payload de prueba genérico
- **`test-stratus-estado.json`** - Payload de prueba para Stratus

## 🚀 Uso Rápido

Todos los scripts pueden ejecutarse desde la raíz del proyecto:

```bash
# Desarrollo
scripts/dev.sh

# Testing Banking
scripts/test-banking-single.sh
scripts/test-banking-load.sh

# Testing otros endpoints
scripts/test-stratus-api.sh
```

## 📋 Prerequisitos

- Quarkus debe estar corriendo (`./mvnw quarkus:dev`)
- `jq` instalado para formateo JSON (opcional pero recomendado)
  ```bash
  brew install jq  # macOS
  ```

## 💡 Tips

- **Ver logs detallados**: Los scripts de Banking muestran instrucciones para revisar logs del servidor
- **Ejecutar desde cualquier lugar**: Todos los scripts ajustan automáticamente su directorio de trabajo
- **Permisos**: Si necesitas dar permisos de ejecución:
  ```bash
  chmod +x scripts/*.sh
  ```
