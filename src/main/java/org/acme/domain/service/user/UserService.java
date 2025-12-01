package org.acme.domain.service.user;

import org.acme.domain.model.user.User;
import org.acme.domain.port.user.UserRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepositoryPort userRepository;

    public Uni<List<User>> findAll() {
        return userRepository.findAll();
    }

    public Uni<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Uni<User> save(User user) {
        return userRepository.save(user);
    }

    public Uni<Void> update(User user) {
        return userRepository.update(user);
    }

    public Uni<Boolean> deleteById(Long id) {
        return userRepository.deleteById(id);
    }
}
