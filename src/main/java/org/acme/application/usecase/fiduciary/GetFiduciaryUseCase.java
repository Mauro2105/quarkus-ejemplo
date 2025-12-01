package org.acme.application.usecase.fiduciary;

import org.acme.application.dto.fiduciary.FiduciaryDto;
import org.acme.application.mapper.FiduciaryApplicationMapper;
import org.acme.domain.service.fiduciary.FiduciaryService;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 📖 APPLICATION USE CASE - GetFiduciaryUseCase
 * 
 * ¿QUÉ HACE ESTE USE CASE?
 * - Obtiene transacciones fiduciarias (por ID, todas, o por estado)
 * - Convierte Domain Model → DTO para respuesta
 * 
 * ¿POR QUÉ ES IMPORTANTE?
 * - Separa la lógica de consulta de la lógica de negocio
 * - Aplica transformaciones para el cliente (ETL en lectura)
 * - No expone el Domain Model directamente
 * 
 * FLUJO:
 * 
 * 1. Cliente → GET /fiduciary/1
 * 2. FiduciaryResource → GetFiduciaryUseCase.findById(1)
 * 3. UseCase → FiduciaryService.findById(1)
 * 4. Service → Repository → BD
 * 5. BD → Repository → Service → UseCase (Domain Model)
 * 6. UseCase → Mapper.toDto() (Domain Model → DTO)
 * 7. UseCase → Resource → Cliente (JSON con fullCustomerName)
 * 
 * TRANSFORMACIÓN EN LECTURA:
 * - BD guarda: firstName="Juan", lastName="Pérez"
 * - Domain Model: tiene getFullCustomerName() que combina
 * - Mapper: llama getFullCustomerName()
 * - DTO: fullCustomerName="Juan Pérez"
 * - Cliente recibe: JSON con campo ya transformado
 */
@ApplicationScoped
public class GetFiduciaryUseCase {

    private static final Logger LOG = Logger.getLogger(GetFiduciaryUseCase.class);

    private final FiduciaryService fiduciaryService;
    private final FiduciaryApplicationMapper mapper;

    public GetFiduciaryUseCase(FiduciaryService fiduciaryService, FiduciaryApplicationMapper mapper) {
        this.fiduciaryService = fiduciaryService;
        this.mapper = mapper;
    }

    /**
     * Busca una transacción por ID
     * 
     * @param id ID de la transacción
     * @return DTO con la transacción (incluyendo fullCustomerName transformado)
     */
    public Uni<FiduciaryDto> findById(Long id) {
        LOG.infof("🔍 UseCase - Finding fiduciary transaction by ID: %s", id);
        
        return fiduciaryService.findById(id)
            .onItem().transform(transaction -> {
                LOG.infof("✅ Transaction found - ID: %s, fullCustomerName: %s", 
                         transaction.getId(), transaction.getFullCustomerName());
                return mapper.toDto(transaction);
            });
    }

    /**
     * Obtiene todas las transacciones
     * 
     * @return Lista de DTOs con todas las transacciones
     */
    public Uni<List<FiduciaryDto>> findAll() {
        LOG.info("🔍 UseCase - Finding all fiduciary transactions");
        
        return fiduciaryService.findAll()
            .onItem().transform(transactions -> {
                LOG.infof("✅ Found %d transactions", transactions.size());
                return transactions.stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
            });
    }

    /**
     * Busca transacciones por estado (SUCCESS/FAILURE)
     * 
     * @param status Estado a filtrar
     * @return Lista de DTOs con transacciones del estado especificado
     */
    public Uni<List<FiduciaryDto>> findByStatus(String status) {
        LOG.infof("🔍 UseCase - Finding fiduciary transactions by status: %s", status);
        
        return fiduciaryService.findByStatus(status)
            .onItem().transform(transactions -> {
                LOG.infof("✅ Found %d transactions with status %s", transactions.size(), status);
                return transactions.stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
            });
    }
}
