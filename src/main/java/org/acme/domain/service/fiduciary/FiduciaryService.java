package org.acme.domain.service.fiduciary;

import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import org.acme.domain.port.fiduciary.FiduciaryRepositoryPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * 🎯 DOMAIN SERVICE - FiduciaryService
 * 
 * ¿QUÉ ES UN DOMAIN SERVICE?
 * - Contiene lógica de negocio que NO pertenece a una entidad específica
 * - Coordina operaciones entre entidades y ports
 * 
 * ¿CUÁNDO USAR DOMAIN SERVICE vs ENTIDAD?
 * - ENTIDAD: Lógica que opera sobre SUS PROPIOS datos
 *   Ejemplo: fiduciaryTransaction.getFullCustomerName()
 * 
 * - DOMAIN SERVICE: Lógica que involucra MÚLTIPLES entidades o decisiones de negocio
 *   Ejemplo: determineKafkaTopic() - decide routing basado en estado
 * 
 * ARQUITECTURA:
 * 
 *   Application Layer          Domain Layer              Infrastructure
 *   ┌──────────────┐          ┌──────────────┐          ┌──────────────┐
 *   │  UseCase     │────────▶ │FiduciaryService│────────▶│ Repository   │
 *   └──────────────┘          └──────────────┘          └──────────────┘
 *                                    │
 *                                    ▼
 *                             ┌──────────────┐
 *                             │FiduciaryTransaction│
 *                             └──────────────┘
 * 
 * RESPONSABILIDADES:
 * - ✅ Delegar operaciones CRUD al repositorio
 * - ✅ Aplicar reglas de negocio complejas
 * - ✅ Determinar routing de mensajes (Kafka topics)
 */
@ApplicationScoped
public class FiduciaryService {

    private final FiduciaryRepositoryPort fiduciaryRepositoryPort;

    public FiduciaryService(FiduciaryRepositoryPort fiduciaryRepositoryPort) {
        this.fiduciaryRepositoryPort = fiduciaryRepositoryPort;
    }

    /**
     * Guarda una transacción fiduciaria
     */
    public Uni<FiduciaryTransaction> save(FiduciaryTransaction transaction) {
        return fiduciaryRepositoryPort.save(transaction);
    }

    /**
     * Busca una transacción por ID
     */
    public Uni<FiduciaryTransaction> findById(Long id) {
        return fiduciaryRepositoryPort.findById(id);
    }

    /**
     * Obtiene todas las transacciones
     */
    public Uni<List<FiduciaryTransaction>> findAll() {
        return fiduciaryRepositoryPort.findAll();
    }

    /**
     * Busca transacciones por estado
     */
    public Uni<List<FiduciaryTransaction>> findByStatus(String status) {
        return fiduciaryRepositoryPort.findByStatus(status);
    }

    /**
     * 📍 LÓGICA DE NEGOCIO: Determinar tópico de Kafka según el estado
     * 
     * ¿POR QUÉ AQUÍ?
     * - Es una decisión de NEGOCIO (routing basado en estado)
     * - NO es responsabilidad de la entidad
     * - NO es responsabilidad del caso de uso
     * - ES lógica reutilizable en diferentes contextos
     * 
     * EJEMPLO:
     * - estado = "SUCCESS" → tópico "fiduciaria-success-out"
     * - estado = "FAILURE" → tópico "fiduciaria-failed-out"
     * 
     * @param transaction La transacción a evaluar
     * @return El nombre del channel de Kafka a usar
     */
    public String determineKafkaTopic(FiduciaryTransaction transaction) {
        if (transaction.isSuccess()) {
            return "fiduciaria-success-out";
        } else if (transaction.isFailure()) {
            return "fiduciaria-failed-out";
        }
        throw new IllegalArgumentException("Invalid estado: " + transaction.getEstado());
    }
}
