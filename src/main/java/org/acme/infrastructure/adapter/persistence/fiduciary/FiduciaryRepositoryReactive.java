package org.acme.infrastructure.adapter.persistence.fiduciary;

import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import org.acme.domain.port.fiduciary.FiduciaryRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * 🔌 INFRASTRUCTURE ADAPTER - FiduciaryRepositoryReactive
 * 
 * ¿QUÉ ES UN ADAPTER?
 * - IMPLEMENTA un Port del dominio
 * - Conecta el dominio con tecnologías externas (BD, APIs, Kafka)
 * - Está en Infrastructure (fuera del dominio)
 * 
 * ARQUITECTURA HEXAGONAL - FLUJO:
 * 
 *   Domain Layer                    Infrastructure Layer
 *   ┌─────────────────────┐        ┌──────────────────────────┐
 *   │ FiduciaryService    │───────▶│ FiduciaryRepositoryPort  │ (Interface)
 *   │ (usa el port)       │        │ (define QUÉ hacer)       │
 *   └─────────────────────┘        └──────────────────────────┘
 *                                             △
 *                                             │ implementa
 *                                             │
 *                          ┌──────────────────────────────────┐
 *                          │ FiduciaryRepositoryReactive      │ (ESTE ARCHIVO)
 *                          │ (implementa CÓMO hacerlo)        │
 *                          └──────────────────────────────────┘
 *                                      │
 *                                      ▼
 *                                  Base de Datos H2
 * 
 * RESPONSABILIDADES:
 * 1. ✅ Implementar las operaciones definidas en el Port
 * 2. ✅ Usar EntityManager (JPA) para persistencia
 * 3. ✅ Convertir Domain Model ↔ Entity usando Mapper
 * 4. ✅ Manejar transacciones (@Transactional)
 * 5. ✅ Retornar Uni<> para programación reactiva
 * 
 * ¿POR QUÉ REACTIVO (Uni<>)?
 * - Quarkus es reactivo por defecto
 * - No bloquea threads
 * - Mejor performance
 * - Escalabilidad
 * 
 * FLUJO DE GUARDADO:
 * 
 * 1. UseCase llama: fiduciaryService.save(transaction)
 * 2. Service llama: fiduciaryRepositoryPort.save(transaction)
 * 3. Este Adapter:
 *    a) Convierte Domain Model → Entity (usando mapper)
 *    b) Persiste Entity con EntityManager
 *    c) Hace flush (ejecuta SQL)
 *    d) Convierte Entity → Domain Model (con ID generado)
 *    e) Retorna Uni<FiduciaryTransaction>
 * 
 * FLUJO DE LECTURA:
 * 
 * 1. UseCase llama: fiduciaryService.findById(1)
 * 2. Service llama: fiduciaryRepositoryPort.findById(1)
 * 3. Este Adapter:
 *    a) Busca Entity con EntityManager
 *    b) Convierte Entity → Domain Model (usando mapper)
 *    c) Domain Model puede calcular fullCustomerName
 *    d) Retorna Uni<FiduciaryTransaction>
 */
@ApplicationScoped
@Transactional
public class FiduciaryRepositoryReactive implements FiduciaryRepositoryPort {

    private final EntityManager em;
    private final FiduciaryMapper fiduciaryMapper;

    /**
     * Constructor injection (CDI)
     * 
     * Quarkus inyecta automáticamente:
     * - EntityManager: Para acceso a la BD
     * - FiduciaryMapper: Para conversiones
     */
    public FiduciaryRepositoryReactive(EntityManager em, FiduciaryMapper fiduciaryMapper) {
        this.em = em;
        this.fiduciaryMapper = fiduciaryMapper;
    }

    /**
     * Guarda una transacción fiduciaria
     * 
     * PASOS:
     * 1. Domain Model → Entity (mapper)
     * 2. persist(entity) - marca para insertar
     * 3. flush() - ejecuta el INSERT inmediatamente
     * 4. Entity ahora tiene ID generado
     * 5. Entity → Domain Model (mapper)
     * 6. Retorna Domain Model con ID
     */
    @Override
    public Uni<FiduciaryTransaction> save(FiduciaryTransaction transaction) {
        return Uni.createFrom().item(() -> {
            // Convertir Domain → Entity
            FiduciaryEntity entity = fiduciaryMapper.toEntity(transaction);
            
            // Guardar en BD
            em.persist(entity);
            em.flush(); // Ejecuta INSERT y obtiene ID
            
            // Convertir Entity → Domain (con ID generado)
            return fiduciaryMapper.toDomain(entity);
        });
    }

    /**
     * Busca una transacción por ID
     * 
     * PASOS:
     * 1. find(FiduciaryEntity.class, id) - SELECT por PK
     * 2. Si existe: Entity → Domain Model
     * 3. Domain Model puede usar getFullCustomerName()
     * 4. Retorna Domain Model
     */
    @Override
    public Uni<FiduciaryTransaction> findById(Long id) {
        return Uni.createFrom().item(() -> {
            FiduciaryEntity entity = em.find(FiduciaryEntity.class, id);
            return entity != null ? fiduciaryMapper.toDomain(entity) : null;
        });
    }

    /**
     * Obtiene todas las transacciones (ordenadas por fecha)
     * 
     * JPQL Query:
     * - SELECT f FROM FiduciaryEntity f
     * - ORDER BY f.createdAt DESC (más reciente primero)
     * 
     * Stream + map:
     * - Convierte cada Entity → Domain Model
     * - toList() crea lista inmutable
     */
    @Override
    public Uni<List<FiduciaryTransaction>> findAll() {
        return Uni.createFrom().item(() -> {
            return em.createQuery(
                    "SELECT f FROM FiduciaryEntity f ORDER BY f.createdAt DESC", 
                    FiduciaryEntity.class)
                    .getResultList()
                    .stream()
                    .map(fiduciaryMapper::toDomain)
                    .toList();
        });
    }

    /**
     * Busca transacciones por estado (SUCCESS/FAILURE)
     * 
     * JPQL Query con parámetro:
     * - WHERE f.estado = :estado
     * - setParameter("estado", estado)
     * 
     * Útil para:
     * - GET /fiduciary?status=SUCCESS
     * - Reportes de transacciones exitosas/fallidas
     */
    @Override
    public Uni<List<FiduciaryTransaction>> findByStatus(String estado) {
        return Uni.createFrom().item(() -> {
            return em.createQuery(
                    "SELECT f FROM FiduciaryEntity f WHERE f.estado = :estado ORDER BY f.createdAt DESC", 
                    FiduciaryEntity.class)
                    .setParameter("estado", estado)
                    .getResultList()
                    .stream()
                    .map(fiduciaryMapper::toDomain)
                    .toList();
        });
    }
}
