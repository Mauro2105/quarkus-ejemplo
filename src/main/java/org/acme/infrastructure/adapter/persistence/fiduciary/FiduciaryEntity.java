package org.acme.infrastructure.adapter.persistence.fiduciary;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 🗄️ INFRASTRUCTURE - FiduciaryEntity
 * 
 * ¿QUÉ ES UNA ENTITY (JPA)?
 * - Representa una TABLA en la base de datos
 * - Modelo de PERSISTENCIA (no de negocio)
 * - Usa anotaciones de JPA/Hibernate
 * 
 * ENTITY vs DOMAIN MODEL:
 * ┌──────────────────────────────────────────────────────┐
 * │ ENTITY (JPA)           │ DOMAIN MODEL                │
 * ├──────────────────────────────────────────────────────┤
 * │ Para la BD             │ Para el negocio             │
 * │ Anotaciones JPA        │ Sin dependencias            │
 * │ Mapea columnas         │ Lógica de negocio           │
 * │ Infrastructure Layer   │ Domain Layer                │
 * └──────────────────────────────────────────────────────┘
 * 
 * ¿POR QUÉ NO USAR EL DOMAIN MODEL DIRECTAMENTE EN LA BD?
 * - ❌ Acopla el dominio con JPA/Hibernate
 * - ❌ Cambios en la BD afectan el dominio
 * - ❌ Dificulta testing del dominio
 * - ✅ Entity permite optimizar la BD independientemente
 * - ✅ Domain Model permanece puro
 * - ✅ Mapper convierte entre ambos
 * 
 * ARQUITECTURA:
 * 
 *   Domain Layer           Infrastructure Layer
 *   ┌──────────────┐       ┌────────────────────┐
 *   │FiduciaryTransaction│ ←─── Mapper ───→ │ FiduciaryEntity │
 *   │ (NEGOCIO)    │       │ (BASE DE DATOS)│
 *   └──────────────┘       └────────────────────┘
 *                                  ↓
 *                          Tabla: fiduciary_transactions
 * 
 * TABLA EN LA BD:
 * CREATE TABLE fiduciary_transactions (
 *   id BIGINT AUTO_INCREMENT PRIMARY KEY,
 *   transaction_id VARCHAR(255),
 *   account_number VARCHAR(255),
 *   amount DOUBLE,
 *   first_name VARCHAR(255),
 *   last_name VARCHAR(255),
 *   bank_name VARCHAR(500),
 *   source VARCHAR(255),
 *   estado VARCHAR(50),
 *   raw_data TEXT,
 *   created_at TIMESTAMP
 * );
 */
@Entity
@Table(name = "fiduciary_transactions")
public class FiduciaryEntity {
    
    /**
     * @Id: Marca el campo como clave primaria
     * @GeneratedValue: La BD genera el valor automáticamente
     * IDENTITY: Usa AUTO_INCREMENT de la BD
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    @Column(name = "transaction_id")
    public String transactionId;
    
    @Column(name = "account_number")
    public String accountNumber;
    
    @Column(name = "amount")
    public Double amount;
    
    /**
     * ⚠️ CAMPOS SEPARADOS EN LA BD
     * 
     * Guardamos firstName y lastName por separado porque:
     * - Permite búsquedas individuales
     * - Normalización de datos
     * - Flexibilidad para ordenar por apellido
     * 
     * La TRANSFORMACIÓN (fullCustomerName) se hace en:
     * - Domain Model (para lógica de negocio)
     * - DTO (para respuesta al cliente)
     * - Event (para Kafka)
     * 
     * Pero NO se guarda en BD porque es un campo CALCULADO.
     */
    @Column(name = "first_name")
    public String firstName;
    
    @Column(name = "last_name")
    public String lastName;
    
    @Column(name = "bank_name", length = 500)
    public String bankName;
    
    @Column(name = "source")
    public String source;
    
    @Column(name = "estado")
    public String estado;
    
    /**
     * columnDefinition = "TEXT"
     * - Almacena JSON completo como texto
     * - Permite auditoría total
     * - Guarda TODOS los campos originales
     */
    @Column(name = "raw_data", columnDefinition = "TEXT")
    public String rawData;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt;
}
