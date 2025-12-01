package org.acme.infrastructure.adapter.persistence.user;

import org.acme.domain.model.user.User;
import org.acme.domain.port.user.UserRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class UserRepositoryReactive implements UserRepositoryPort {

    private final EntityManager em;
    private final UserMapper userMapper;

    public UserRepositoryReactive(EntityManager em, UserMapper userMapper) {
        this.em = em;
        this.userMapper = userMapper;
    }

    @Override
    public Uni<List<User>> findAll() {
        return Uni.createFrom().item(() -> {
            List<User> result = em.createQuery("select u from UserEntity u", UserEntity.class)
                    .getResultList()
                    .stream()
                    .map(userMapper::toDomain)
                    .toList();
            return result;
        });
    }

    @Override
    public Uni<User> findById(Long id) {
        return Uni.createFrom().item(() -> {
            UserEntity entity = em.find(UserEntity.class, id);
            User result = userMapper.toDomain(entity);
            return result;
        });
    }

    @Override
    public Uni<User> save(User user) {
        return Uni.createFrom().item(() -> {
            UserEntity entity = userMapper.toEntity(user);
            em.persist(entity);
            em.flush();
            User result = userMapper.toDomain(entity);
            return result;
        });
    }

    @Override
    public Uni<Void> update(User user) {
        return Uni.createFrom().item(() -> {
            UserEntity entity = em.find(UserEntity.class, user.getId());
            if (entity == null) {
                throw new IllegalArgumentException("User not found");
            }
            entity.name = user.getName();
            entity.country = user.getCountry();
            entity.username = user.getUsername();
            em.merge(entity);
            em.flush();
            return null;
        });
    }

    @Override
    public Uni<Boolean> deleteById(Long id) {
        return Uni.createFrom().item(() -> {
            UserEntity entity = em.find(UserEntity.class, id);
            if (entity != null) {
                em.remove(entity);
                em.flush();
                return true;
            }
            return false;
        });
    }
}
