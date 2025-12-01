package org.acme.application.mapper;

import org.acme.application.dto.fiduciary.FiduciaryDto;
import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 🔄 APPLICATION MAPPER - FiduciaryApplicationMapper
 * 
 * ¿QUÉ ES UN MAPPER?
 * - Convierte entre objetos de diferentes capas
 * - Separa las preocupaciones de cada capa
 * - Usa MapStruct (generación de código en compile-time)
 * 
 * ¿POR QUÉ USAR MAPPERS?
 * - ✅ Separa el Domain Model del DTO
 * - ✅ Permite cambios en el API sin tocar el dominio
 * - ✅ Aplica transformaciones de datos
 * - ✅ Código generado automáticamente (sin reflexión)
 * 
 * MAPPERS EN ARQUITECTURA HEXAGONAL:
 * 
 *   Application Layer                    Domain Layer
 *   ┌─────────────────┐                 ┌──────────────┐
 *   │  FiduciaryDto   │ ←─── Mapper ──→ │FiduciaryTransaction│
 *   │  (OUTPUT)       │                 │ (CORE)       │
 *   └─────────────────┘                 └──────────────┘
 *         ↓                                     ↑
 *    JSON Response                         Business Logic
 * 
 * TIPOS DE MAPPERS EN EL PROYECTO:
 * 
 * 1. APPLICATION MAPPER (este archivo)
 *    - Domain Model ↔ DTO
 *    - Para comunicación con el cliente
 * 
 * 2. INFRASTRUCTURE MAPPER (persistence/)
 *    - Domain Model ↔ Entity (JPA)
 *    - Para comunicación con la BD
 * 
 * ¿POR QUÉ 2 MAPPERS?
 * - Application: Enfocado en el API (qué devolver al cliente)
 * - Infrastructure: Enfocado en persistencia (cómo guardar en BD)
 * - Permite que cambien independientemente
 * 
 * TRANSFORMACIÓN ETL EN ESTE MAPPER:
 * - Domain tiene: firstName, lastName (separados)
 * - DTO tiene: fullCustomerName (combinado)
 * - Mapper aplica: expression = "java(transaction.getFullCustomerName())"
 */
@Mapper(componentModel = "cdi")
public interface FiduciaryApplicationMapper {

    /**
     * Convierte Domain Model → DTO
     * 
     * @Mapping: Define reglas de mapeo personalizadas
     * 
     * MAPEOS AUTOMÁTICOS (mismo nombre):
     * - id → id
     * - transactionId → transactionId
     * - accountNumber → accountNumber
     * - amount → amount
     * - bankName → bankName
     * - source → source
     * - estado → estado
     * - createdAt → createdAt
     * 
     * MAPEO CON TRANSFORMACIÓN:
     * - fullCustomerName: Llama al método getFullCustomerName()
     *   que combina firstName + lastName
     * 
     * EJEMPLO:
     * Domain:
     *   firstName = "Juan"
     *   lastName = "Pérez"
     * 
     * DTO después del mapeo:
     *   fullCustomerName = "Juan Pérez"
     */
    @Mapping(target = "fullCustomerName", expression = "java(transaction.getFullCustomerName())")
    FiduciaryDto toDto(FiduciaryTransaction transaction);

    /**
     * Convierte DTO → Domain Model
     * 
     * NOTA: Este método raramente se usa porque:
     * - El INPUT viene como Command (no DTO)
     * - El DTO es principalmente OUTPUT
     * 
     * Pero lo incluimos por completitud y por si se necesita
     * en operaciones de actualización.
     * 
     * @Mapping ignore: No intentamos mapear fullCustomerName
     * porque en Domain está separado en firstName/lastName
     */
    @Mapping(target = "firstName", ignore = true)
    @Mapping(target = "lastName", ignore = true)
    @Mapping(target = "rawData", ignore = true)
    FiduciaryTransaction toDomain(FiduciaryDto dto);
}
