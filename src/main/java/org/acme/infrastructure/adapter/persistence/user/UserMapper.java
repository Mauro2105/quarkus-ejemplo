package org.acme.infrastructure.adapter.persistence.user;

import org.acme.domain.model.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public interface UserMapper {
    User toDomain(UserEntity entity);
    UserEntity toEntity(User domain);
}
