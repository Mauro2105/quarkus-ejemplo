package org.acme.application.usecase.user;

import org.acme.domain.model.user.User;
import org.acme.domain.service.user.UserService;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class GetUserUseCase {

    private final UserService userService;

    public GetUserUseCase(UserService userService) {
        this.userService = userService;
    }

    public Uni<List<User>> findAll() {
        return userService.findAll();
    }

    public Uni<User> findById(Long id) {
        return userService.findById(id);
    }
}
