package org.acme.infrastructure.adapter.rest.fiduciary;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.acme.application.commands.fiduciary.CreateFiduciaryCommand;
import org.acme.application.usecase.fiduciary.CreateFiduciaryUseCase;
import org.acme.application.usecase.fiduciary.GetFiduciaryUseCase;
import org.acme.application.dto.fiduciary.FiduciaryDto;

import io.smallrye.mutiny.Uni;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

/**
 * 🌐 INFRASTRUCTURE ADAPTER - FiduciaryResource (REST API)
 * 
 * ¿QUÉ ES UN RESOURCE (JAX-RS)?
 * - Expone endpoints HTTP/REST
 * - Punto de ENTRADA al sistema (Inbound Adapter)
 * - Recibe requests HTTP, devuelve responses JSON
 * 
 * ARQUITECTURA HEXAGONAL - ADAPTER INBOUND:
 * 
 *   External World          Infrastructure        Application         Domain
 *   ┌──────────────┐       ┌──────────────┐      ┌──────────┐      ┌────────┐
 *   │ HTTP Client  │──────▶│FiduciaryResource│───▶│ UseCase  │─────▶│Service │
 *   │ (Postman,    │       │ (REST API)   │      │          │      │        │
 *   │  Frontend)   │       └──────────────┘      └──────────┘      └────────┘
 *   └──────────────┘
 * 
 * RESPONSABILIDADES:
 * 1. ✅ Exponer endpoints HTTP (GET, POST, etc.)
 * 2. ✅ Validar requests (formato, campos requeridos)
 * 3. ✅ Convertir JSON → Command
 * 4. ✅ Delegar lógica a Use Cases
 * 5. ✅ Convertir Domain/DTO → JSON response
 * 6. ✅ Manejar códigos HTTP (200, 201, 404, 500)
 * 7. ❌ NO contiene lógica de negocio
 * 
 * ENDPOINTS:
 * 
 * POST   /fiduciary          → Crear transacción
 * GET    /fiduciary          → Listar todas
 * GET    /fiduciary/{id}     → Obtener por ID
 * GET    /fiduciary/estado/{estado} → Filtrar por estado
 * 
 * EJEMPLO DE REQUEST:
 * POST http://localhost:8080/fiduciary
 * {
 *   "F01100": "TXN-789",
 *   "F01200": "9876543210",
 *   "F01300": 25000.75,
 *   "F01400": "María",
 *   "F01500": "González",
 *   "F01600": "Banco Internacional",
 *   "fuente": "Fiduciaria",
 *   "estado": "SUCCESS"
 * }
 * 
 * EJEMPLO DE RESPONSE:
 * HTTP 201 Created
 * Location: /fiduciary/1
 * {
 *   "id": 1,
 *   "transactionId": "TXN-789",
 *   "accountNumber": "9876543210",
 *   "amount": 25000.75,
 *   "fullCustomerName": "María González",  ← CAMPO TRANSFORMADO
 *   "bankName": "Banco Internacional",
 *   "estado": "SUCCESS",
 *   "createdAt": "2025-12-01T10:45:00"
 * }
 * 
 * ANOTACIONES JAX-RS:
 * - @Path: Ruta base del recurso
 * - @GET, @POST: Métodos HTTP
 * - @Produces: Tipo de respuesta (JSON)
 * - @Consumes: Tipo de request (JSON)
 * - @PathParam: Parámetro en la URL
 * - @Blocking: Ejecuta en thread pool (no reactivo puro)
 */
@Path("/fiduciary")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class FiduciaryResource {

    private static final Logger LOG = Logger.getLogger(FiduciaryResource.class);

    private final CreateFiduciaryUseCase createFiduciaryUseCase;
    private final GetFiduciaryUseCase getFiduciaryUseCase;

    /**
     * Constructor injection (CDI)
     * Quarkus inyecta automáticamente los Use Cases
     */
    public FiduciaryResource(CreateFiduciaryUseCase createFiduciaryUseCase,
                            GetFiduciaryUseCase getFiduciaryUseCase) {
        this.createFiduciaryUseCase = createFiduciaryUseCase;
        this.getFiduciaryUseCase = getFiduciaryUseCase;
    }

    /**
     * GET /fiduciary
     * 
     * Obtiene todas las transacciones fiduciarias
     * 
     * RESPONSE:
     * HTTP 200 OK
     * [
     *   {
     *     "id": 1,
     *     "fullCustomerName": "María González",
     *     ...
     *   }
     * ]
     */
    @GET
    public Uni<List<FiduciaryDto>> getAll() {
        LOG.info("📥 GET /fiduciary - Fetching all transactions");
        return getFiduciaryUseCase.findAll();
    }

    /**
     * GET /fiduciary/{id}
     * 
     * Obtiene una transacción por ID
     * 
     * EJEMPLO: GET /fiduciary/1
     * 
     * RESPONSES:
     * - 200 OK: Transacción encontrada
     * - 404 NOT FOUND: No existe
     */
    @GET
    @Path("/{id}")
    public Uni<Response> getById(@PathParam("id") Long id) {
        LOG.infof("📥 GET /fiduciary/%d - Fetching transaction by ID", id);
        
        return getFiduciaryUseCase.findById(id)
                .onItem().transform(dto -> {
                    if (dto == null) {
                        LOG.warnf("❌ Transaction with ID %d not found", id);
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }
                    LOG.infof("✅ Transaction found - fullCustomerName: %s", dto.getFullCustomerName());
                    return Response.ok(dto).build();
                });
    }

    /**
     * GET /fiduciary/estado/{estado}
     * 
     * Filtra transacciones por estado
     * 
     * EJEMPLOS:
     * - GET /fiduciary/estado/SUCCESS
     * - GET /fiduciary/estado/FAILURE
     * 
     * RESPONSE:
     * HTTP 200 OK
     * [
     *   { "id": 1, "estado": "SUCCESS", ... },
     *   { "id": 3, "estado": "SUCCESS", ... }
     * ]
     */
    @GET
    @Path("/estado/{estado}")
    public Uni<List<FiduciaryDto>> getByEstado(@PathParam("estado") String estado) {
        LOG.infof("📥 GET /fiduciary/estado/%s - Filtering by status", estado);
        return getFiduciaryUseCase.findByStatus(estado);
    }

    /**
     * POST /fiduciary
     * 
     * Crea una nueva transacción fiduciaria
     * 
     * FLUJO:
     * 1. Recibe JSON → Jackson deserializa a CreateFiduciaryCommand
     * 2. Command tiene campos extraídos (F01100, F01400, etc.)
     * 3. UseCase crea Domain Model
     * 4. Domain Model calcula fullCustomerName (ETL)
     * 5. Se guarda en BD
     * 6. Se publica a Kafka con campo transformado
     * 7. Se devuelve DTO al cliente
     * 
     * REQUEST:
     * POST /fiduciary
     * {
     *   "F01400": "Juan",
     *   "F01500": "Pérez",
     *   ...
     * }
     * 
     * RESPONSE:
     * HTTP 201 Created
     * Location: /fiduciary/1
     * {
     *   "id": 1,
     *   "fullCustomerName": "Juan Pérez",  ← TRANSFORMADO
     *   ...
     * }
     * 
     * ERROR RESPONSE:
     * HTTP 500 Internal Server Error
     * {
     *   "error": "Database connection failed"
     * }
     */
    @POST
    public Uni<Response> create(CreateFiduciaryCommand command) {
        LOG.infof("📥 POST /fiduciary - estado: %s, fuente: %s, transactionId: %s", 
                  command.getEstado(), command.getSource(), command.getTransactionId());
        LOG.infof("📊 Customer data - firstName: %s, lastName: %s", 
                  command.getFirstName(), command.getLastName());
        
        return createFiduciaryUseCase.execute(command)
                .onItem().transform(transaction -> {
                    // Convertir Domain Model → DTO (aplica transformación)
                    FiduciaryDto dto = new FiduciaryDto(
                        transaction.getId(),
                        transaction.getTransactionId(),
                        transaction.getAccountNumber(),
                        transaction.getAmount(),
                        transaction.getFullCustomerName(),  // ⭐ CAMPO TRANSFORMADO
                        transaction.getBankName(),
                        transaction.getSource(),
                        transaction.getEstado(),
                        transaction.getCreatedAt()
                    );
                    
                    LOG.infof("✅ Transaction created - ID: %s, fullCustomerName: %s", 
                             dto.getId(), dto.getFullCustomerName());
                    
                    // HTTP 201 Created con Location header
                    return Response.created(URI.create("/fiduciary/" + transaction.getId()))
                            .entity(dto)
                            .build();
                })
                .onFailure().recoverWithItem(throwable -> {
                    LOG.errorf("❌ Error creating fiduciary transaction: %s", throwable.getMessage());
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(Map.of("error", throwable.getMessage()))
                            .build();
                });
    }
}
