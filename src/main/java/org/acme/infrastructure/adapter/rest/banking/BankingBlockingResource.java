package org.acme.infrastructure.adapter.rest.banking;

import java.net.URI;
import java.util.Map;

import org.acme.application.commands.banking.CreateBankingCommand;
import org.acme.application.usecase.banking.CreateBankingBlockingUseCase;
import org.acme.application.mapper.BankingApplicationMapper;
import org.acme.application.dto.banking.BankingDto;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

/**
 * 🐌 BLOCKING ENDPOINT - Banking Transactions
 * 
 * Este endpoint demuestra el modelo BLOQUEANTE tradicional:
 * 
 * CARACTERÍSTICAS:
 * - Usa @Blocking (worker threads)
 * - Bloquea el thread durante I/O (Thread.sleep)
 * - Un thread = Una request a la vez
 * - Escalabilidad limitada por pool de threads
 * 
 * VISUALIZACIÓN DE THREADS:
 * - Logs muestran thread ID y nombre en cada paso
 * - Observa cómo el MISMO thread se usa siempre
 * - El thread queda BLOQUEADO durante toda la operación
 * - Compara con /banking/reactive
 * 
 * PRUEBA:
 * curl -X POST http://localhost:8080/banking/blocking \
 *   -H "Content-Type: application/json" \
 *   -d '{"transactionId":"TX-002","accountFrom":"ACC-123","accountTo":"ACC-456","amount":1000,"transactionType":"TRANSFER"}'
 */
@Path("/banking/blocking")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class BankingBlockingResource {

    private static final Logger LOG = Logger.getLogger(BankingBlockingResource.class);

    private final CreateBankingBlockingUseCase createBankingUseCase;
    private final BankingApplicationMapper mapper;

    public BankingBlockingResource(CreateBankingBlockingUseCase createBankingUseCase,
                                   BankingApplicationMapper mapper) {
        this.createBankingUseCase = createBankingUseCase;
        this.mapper = mapper;
    }

    @POST
    public Response create(CreateBankingCommand command) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("🐌 [BLOCKING-API] REQUEST START - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, command.getTransactionId());
        
        long startTime = System.currentTimeMillis();

        try {
            var transaction = createBankingUseCase.execute(command);
            
            String threadNameEnd = Thread.currentThread().getName();
            long threadIdEnd = Thread.currentThread().getId();
            long duration = System.currentTimeMillis() - startTime;
            
            LOG.infof("🐌 [BLOCKING-API] REQUEST END - Thread[%d-%s] - Duration: %dms - TX: %s", 
                     threadIdEnd, threadNameEnd, duration, command.getTransactionId());
            
            if (threadName.equals(threadNameEnd)) {
                LOG.infof("✅ [BLOCKING-API] SAME thread throughout (expected in blocking mode)");
            } else {
                LOG.warnf("⚠️ [BLOCKING-API] Thread changed (unexpected!)");
            }
            
            BankingDto dto = mapper.toDto(transaction);
            return Response.created(URI.create("/banking/blocking/" + transaction.getId()))
                    .entity(Map.of(
                        "transaction", dto,
                        "metadata", Map.of(
                            "mode", "BLOCKING",
                            "startThread", threadName,
                            "endThread", threadNameEnd,
                            "threadChanged", !threadName.equals(threadNameEnd),
                            "totalDurationMs", duration
                        )
                    ))
                    .build();
        } catch (Exception e) {
            LOG.errorf("❌ [BLOCKING-API] ERROR - %s", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}
