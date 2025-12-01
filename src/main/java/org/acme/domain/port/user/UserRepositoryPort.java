package org.acme.domain.port.user;

import org.acme.domain.model.user.User;

import io.smallrye.mutiny.Uni;
import java.util.List;

public interface UserRepositoryPort {
    Uni<List<User>> findAll();
    Uni<User> findById(Long id);
    Uni<User> save(User user);
    Uni<Void> update(User user);
    Uni<Boolean> deleteById(Long id);
}
