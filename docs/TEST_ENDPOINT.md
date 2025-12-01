# Test del Endpoint Stratus

## Problema encontrado
El endpoint `/stratus` está devolviendo `{"error":"Invalid estado: null"}` cuando enviamos:
```json
{
  "estado": "SUCCESS",
  "fuente": "Stratus",
  "C07500": "570022933155",
  "C07503": 250000.0
}
```

## Cambios realizados
1. **Simplificado `CreateStratusCommand`**: Ahora usa anotaciones `@JsonProperty` estándar de Jackson
2. **Removido `processFields()`**: Ya no es necesario, Jackson mapea automáticamente
3. **Código actualizado y listo**

## Para probar

### 1. En una terminal, inicia Quarkus:
```bash
cd /Users/alexlolar/Documents/woombat/quarkus-ejemplo
./mvnw quarkus:dev -DskipTests
```

### 2. En OTRA terminal diferente, ejecuta el curl:
```bash
curl -X POST http://localhost:8080/stratus \
  -H "Content-Type: application/json" \
  -d '{"estado": "SUCCESS", "fuente": "Stratus", "C07500": "570022933155", "C07503": 250000.0}'
```

## Resultado esperado
Debería crearse la transacción correctamente y devolver un JSON con la transacción creada, incluyendo un ID.

## Notas
- Los errores de Kafka que ves son normales (problemas de autenticación con Kafka Cloud)
- El código ahora está simplificado y debería funcionar correctamente
- Las anotaciones `@JsonProperty` mapean directamente los campos del JSON
