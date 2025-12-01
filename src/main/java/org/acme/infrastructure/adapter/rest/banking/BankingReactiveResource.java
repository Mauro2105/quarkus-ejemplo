package org.acme.infrastructure.adapter.rest.banking;

import java.net.URI;
import java.util.Map;

import org.acme.application.commands.banking.CreateBankingCommand;
import org.acme.application.usecase.banking.CreateBankingReactiveUseCase;
import org.acme.application.mapper.BankingApplicationMapper;
import org.acme.application.dto.banking.BankingDto;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

/**
 * ⚡ REACTIVE ENDPOINT - Banking Transactions
 * 
 * Este endpoint demuestra el modelo REACTIVO de Quarkus:
 * 
 * CARACTERÍSTICAS:
 * - Usa Uni<> (programación reactiva)
 * - NO bloquea threads durante I/O
 * - Un thread puede manejar múltiples requests
 * - Escalabilidad alta
 * 
 * VISUALIZACIÓN DE THREADS:
 * - Logs muestran thread ID y nombre en cada paso
 * - Observa cómo el thread puede cambiar durante el flujo
 * - Compara con /banking/blocking
 * 
 * PRUEBA:
 * curl -X POST http://localhost:8080/banking/reactive \
 *   -H "Content-Type: application/json" \
 *   -d '{"transactionId":"TX-001","accountFrom":"ACC-123","accountTo":"ACC-456","amount":1000,"transactionType":"TRANSFER"}'
 */
@Path("/banking/reactive")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BankingReactiveResource {

    private static final Logger LOG = Logger.getLogger(BankingReactiveResource.class);

    private final CreateBankingReactiveUseCase createBankingUseCase;
    private final BankingApplicationMapper mapper;

    public BankingReactiveResource(CreateBankingReactiveUseCase createBankingUseCase,
                                   BankingApplicationMapper mapper) {
        this.createBankingUseCase = createBankingUseCase;
        this.mapper = mapper;
    }

    @POST
    public Uni<Response> create(CreateBankingCommand command) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("⚡ [REACTIVE-API] REQUEST START - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, command.getTransactionId());
        
        long startTime = System.currentTimeMillis();

        return createBankingUseCase.execute(command)
                .onItem().transform(transaction -> {
                    String threadNameEnd = Thread.currentThread().getName();
                    long threadIdEnd = Thread.currentThread().getId();
                    long duration = System.currentTimeMillis() - startTime;
                    
                    LOG.infof("⚡ [REACTIVE-API] REQUEST END - Thread[%d-%s] - Duration: %dms - TX: %s", 
                             threadIdEnd, threadNameEnd, duration, command.getTransactionId());
                    
                    if (!threadName.equals(threadNameEnd)) {
                        LOG.infof("🔄 [REACTIVE-API] Thread CHANGED! Start: %s → End: %s", 
                                 threadName, threadNameEnd);
                    } else {
                        LOG.infof("✅ [REACTIVE-API] SAME thread throughout request (rare but possible)");
                    }
                    
                    BankingDto dto = mapper.toDto(transaction);
                    return Response.created(URI.create("/banking/reactive/" + transaction.getId()))
                            .entity(Map.of(
                                "transaction", dto,
                                "metadata", Map.of(
                                    "mode", "REACTIVE",
                                    "startThread", threadName,
                                    "endThread", threadNameEnd,
                                    "threadChanged", !threadName.equals(threadNameEnd),
                                    "totalDurationMs", duration
                                )
                            ))
                            .build();
                })
                .onFailure().recoverWithItem(throwable -> {
                    LOG.errorf("❌ [REACTIVE-API] ERROR - %s", throwable.getMessage());
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(Map.of("error", throwable.getMessage()))
                            .build();
                });
    }
}
