
package org.acme.infrastructure.adapter.rest.user;

import java.net.URI;
import java.util.List;

import org.acme.application.commands.user.CreateUserCommand;
import org.acme.application.commands.user.UpdateUserCommand;
import org.acme.application.usecase.user.CreateUserUseCase;
import org.acme.application.usecase.user.DeleteUserUseCase;
import org.acme.application.usecase.user.GetUserUseCase;
import org.acme.application.usecase.user.UpdateUserUseCase;
import org.acme.domain.model.user.User;

import io.smallrye.mutiny.Uni;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/users")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class UserResource {

    private final CreateUserUseCase createUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;

    public UserResource(CreateUserUseCase createUserUseCase, DeleteUserUseCase deleteUserUseCase,
                        GetUserUseCase getUserUseCase, UpdateUserUseCase updateUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
    }

    @GET
    public Uni<List<User>> getAll() {
        return getUserUseCase.findAll();
    }

    @GET
    @Path("/{id}")
    public Uni<User> getById(@PathParam("id") Long id) {
        return getUserUseCase.findById(id);
    }

    @POST
    public Uni<Response> create(CreateUserCommand command) {
        return createUserUseCase.execute(command)
                .onItem().transform(u -> URI.create("/users/" + u.getId()))
                .onItem().transform(uri -> Response.created(uri).build());
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> update(@PathParam("id") Long id, UpdateUserCommand command) {
        return updateUserUseCase.execute(id, command)
                .onItem().transform(v -> Response.ok().build())
                .onFailure().recoverWithItem(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> delete(@PathParam("id") Long id) {
        return deleteUserUseCase.execute(id)
                .onItem().transform(deleted -> deleted ? Response.noContent().build() : Response.status(Response.Status.NOT_FOUND).build());
    }
}
