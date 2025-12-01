package org.acme.application.usecase.user;

import org.acme.domain.service.user.UserService;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DeleteUserUseCase {

    private final UserService userService;

    public DeleteUserUseCase(UserService userService) {
        this.userService = userService;
    }

    public Uni<Boolean> execute(Long id) {
        return userService.deleteById(id);
    }
}
