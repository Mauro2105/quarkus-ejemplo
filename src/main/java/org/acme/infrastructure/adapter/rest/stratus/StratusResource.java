package org.acme.infrastructure.adapter.rest.stratus;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.acme.application.commands.stratus.CreateStratusCommand;
import org.acme.application.usecase.stratus.CreateStratusUseCase;
import org.acme.application.usecase.stratus.GetStratusUseCase;
import org.acme.application.mapper.StratusApplicationMapper;
import org.acme.application.dto.stratus.StratusDto;
import org.acme.domain.model.stratus.StratusTransaction;

import io.smallrye.mutiny.Uni;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

@Path("/stratus")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class StratusResource {

    private static final Logger LOG = Logger.getLogger(StratusResource.class);

    private final CreateStratusUseCase createStratusUseCase;
    private final GetStratusUseCase getStratusUseCase;
    private final StratusApplicationMapper stratusApplicationMapper;

    public StratusResource(CreateStratusUseCase createStratusUseCase, 
                          GetStratusUseCase getStratusUseCase,
                          StratusApplicationMapper stratusApplicationMapper) {
        this.createStratusUseCase = createStratusUseCase;
        this.getStratusUseCase = getStratusUseCase;
        this.stratusApplicationMapper = stratusApplicationMapper;
    }

    @GET
    public Uni<List<StratusDto>> getAll() {
        return getStratusUseCase.findAll()
                .onItem().transform(list -> list.stream()
                        .map(stratusApplicationMapper::toDto)
                        .toList());
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getById(@PathParam("id") Long id) {
        return getStratusUseCase.findById(id)
                .onItem().transform(transaction -> {
                    if (transaction == null) {
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }
                    return Response.ok(stratusApplicationMapper.toDto(transaction)).build();
                });
    }

    @GET
    @Path("/estado/{estado}")
    public Uni<List<StratusDto>> getByEstado(@PathParam("estado") String estado) {
        return getStratusUseCase.findByStatus(estado)
                .onItem().transform(list -> list.stream()
                        .map(stratusApplicationMapper::toDto)
                        .toList());
    }

    @POST
    public Uni<Response> create(CreateStratusCommand command) {
        LOG.infof("📥 Received Stratus request - estado: %s, fuente: %s, C07500: %s", 
                  command.getEstado(), command.getSource(), command.getTransactionId());
        
        return createStratusUseCase.execute(command)
                .onItem().transform(transaction -> {
                    StratusDto dto = stratusApplicationMapper.toDto(transaction);
                    return Response.created(URI.create("/stratus/" + transaction.getId()))
                            .entity(dto)
                            .build();
                })
                .onFailure().recoverWithItem(throwable -> {
                    LOG.errorf("❌ Error creating Stratus transaction: %s", throwable.getMessage());
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(Map.of("error", throwable.getMessage()))
                            .build();
                });
    }
}
