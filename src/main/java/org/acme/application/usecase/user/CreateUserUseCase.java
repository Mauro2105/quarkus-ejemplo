package org.acme.application.usecase.user;

import org.acme.application.commands.user.CreateUserCommand;
import org.acme.domain.model.user.User;
import org.acme.domain.service.user.UserService;
import org.acme.domain.port.message.MessageBrokerPort;
import org.acme.domain.event.UserCreatedEvent;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreateUserUseCase {

    private final UserService userService;
    private final MessageBrokerPort messageBrokerPort;

    public CreateUserUseCase(UserService userService, MessageBrokerPort messageBrokerPort) {
        this.userService = userService;
        this.messageBrokerPort = messageBrokerPort;
    }

    public Uni<User> execute(CreateUserCommand command) {
        User user = new User(null, command.getName(), command.getCountry(), command.getUsername());
        return userService.save(user)
                .onItem().call(u -> messageBrokerPort.sendMessage("users-out", new UserCreatedEvent(u.getId(), u.getName(), u.getCountry(), u.getUsername())));
    }
}
