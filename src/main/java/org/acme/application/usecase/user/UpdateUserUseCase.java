package org.acme.application.usecase.user;

import org.acme.application.commands.user.UpdateUserCommand;
import org.acme.domain.model.user.User;
import org.acme.domain.service.user.UserService;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UpdateUserUseCase {

    private final UserService userService;

    public UpdateUserUseCase(UserService userService) {
        this.userService = userService;
    }

    public Uni<Void> execute(Long id, UpdateUserCommand command) {
        User user = new User(id, command.getName(), command.getCountry(), command.getUsername());
        return userService.update(user);
    }
}
