package org.acme.domain.port.fiduciary;

import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import io.smallrye.mutiny.Uni;
import java.util.List;

/**
 * 🔌 DOMAIN PORT (Outbound) - FiduciaryRepositoryPort
 * 
 * ¿QUÉ ES UN PORT?
 * - Es una INTERFAZ que define un contrato
 * - Define QUÉ necesita el dominio, NO CÓMO se implementa
 * 
 * ¿POR QUÉ ES OUTBOUND?
 * - El dominio USA este servicio (sale del dominio)
 * - Se implementa en Infrastructure (fuera del dominio)
 * 
 * ARQUITECTURA HEXAGONAL:
 * 
 *   Domain (Core)              Infrastructure (Adapters)
 *   ┌─────────────────┐       ┌──────────────────────────┐
 *   │ FiduciaryService│───────▶│ FiduciaryRepositoryReactive │
 *   │ (usa el port)   │       │ (implementa el port)     │
 *   └─────────────────┘       └──────────────────────────┘
 *         │
 *         ▼
 *   ┌─────────────────┐
 *   │FiduciaryRepositoryPort│  ← ESTE PORT (Interface)
 *   │ (define contrato)│
 *   └─────────────────┘
 * 
 * BENEFICIOS:
 * - ✅ Domain NO depende de Hibernate, JPA, H2, etc.
 * - ✅ Puedes cambiar la BD sin tocar el dominio
 * - ✅ Facilita testing (mocks fáciles)
 * - ✅ Inversión de dependencias (SOLID)
 */
public interface FiduciaryRepositoryPort {
    
    /**
     * Guarda una transacción fiduciaria
     * @param transaction La transacción a guardar
     * @return La transacción guardada con ID asignado
     */
    Uni<FiduciaryTransaction> save(FiduciaryTransaction transaction);
    
    /**
     * Busca una transacción por ID
     * @param id ID de la transacción
     * @return La transacción encontrada o vacío
     */
    Uni<FiduciaryTransaction> findById(Long id);
    
    /**
     * Obtiene todas las transacciones
     * @return Lista de todas las transacciones
     */
    Uni<List<FiduciaryTransaction>> findAll();
    
    /**
     * Busca transacciones por estado (SUCCESS/FAILURE)
     * @param status El estado a filtrar
     * @return Lista de transacciones con ese estado
     */
    Uni<List<FiduciaryTransaction>> findByStatus(String status);
}
