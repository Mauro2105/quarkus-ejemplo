package org.acme.infrastructure.adapter.persistence.fiduciary;

import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import org.mapstruct.Mapper;

/**
 * 🔄 INFRASTRUCTURE MAPPER - FiduciaryMapper
 * 
 * ¿QUÉ ES ESTE MAPPER?
 * - Convierte entre Domain Model ↔ Entity (JPA)
 * - Separa el dominio de la capa de persistencia
 * 
 * ¿POR QUÉ ES DIFERENTE AL APPLICATION MAPPER?
 * 
 * Hay DOS tipos de mappers en Arquitectura Hexagonal:
 * 
 * 1. APPLICATION MAPPER (FiduciaryApplicationMapper)
 *    - Domain Model ↔ DTO
 *    - Para comunicación con el CLIENTE (API REST)
 *    - Aplica transformaciones para la PRESENTACIÓN
 *    - Ejemplo: Combina firstName + lastName → fullCustomerName
 * 
 * 2. INFRASTRUCTURE MAPPER (este archivo)
 *    - Domain Model ↔ Entity (JPA)
 *    - Para comunicación con la BASE DE DATOS
 *    - Mapeo directo, sin transformaciones
 *    - Ejemplo: firstName se guarda como firstName
 * 
 * FLUJO COMPLETO:
 * 
 *   Cliente (JSON)
 *        ↓
 *   Command
 *        ↓
 *   UseCase → crea Domain Model
 *        ↓
 *   Infrastructure Mapper → convierte a Entity
 *        ↓
 *   Repository → guarda en BD
 *        ↓
 *   BD (tabla fiduciary_transactions)
 * 
 * LECTURA:
 * 
 *   BD → Entity
 *        ↓
 *   Infrastructure Mapper → Domain Model
 *        ↓
 *   UseCase
 *        ↓
 *   Application Mapper → DTO (aplica transformación)
 *        ↓
 *   Cliente recibe JSON con fullCustomerName
 * 
 * ¿POR QUÉ MAPEO DIRECTO AQUÍ?
 * - La BD guarda datos ATÓMICOS (firstName, lastName separados)
 * - No guardamos campos calculados en la BD
 * - La transformación se hace en memoria (Domain Model)
 * - Esto permite flexibilidad y normalización
 */
@Mapper(componentModel = "cdi")
public interface FiduciaryMapper {

    /**
     * Convierte Entity (JPA) → Domain Model
     * 
     * Cuando se lee de la BD:
     * Entity tiene: firstName="Juan", lastName="Pérez"
     * Domain Model tendrá: firstName="Juan", lastName="Pérez"
     * 
     * El Domain Model luego puede calcular:
     * getFullCustomerName() → "Juan Pérez"
     * 
     * MAPEO AUTOMÁTICO (todos los campos coinciden):
     * - id → id
     * - transactionId → transactionId
     * - accountNumber → accountNumber
     * - amount → amount
     * - firstName → firstName
     * - lastName → lastName
     * - bankName → bankName
     * - source → source
     * - estado → estado
     * - rawData → rawData
     * - createdAt → createdAt
     */
    FiduciaryTransaction toDomain(FiduciaryEntity entity);

    /**
     * Convierte Domain Model → Entity (JPA)
     * 
     * Cuando se guarda en la BD:
     * Domain Model tiene: firstName="Juan", lastName="Pérez"
     * Entity guardará: firstName="Juan", lastName="Pérez"
     * 
     * NOTA: fullCustomerName NO se guarda porque:
     * - Es un campo CALCULADO
     * - Se obtiene con getFullCustomerName()
     * - No tiene sentido duplicar información
     * - Evita inconsistencias
     * 
     * BENEFICIO:
     * Si cambias el nombre, fullCustomerName se recalcula automáticamente
     */
    FiduciaryEntity toEntity(FiduciaryTransaction domain);
}
