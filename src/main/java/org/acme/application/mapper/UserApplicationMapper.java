package org.acme.application.mapper;

import org.acme.application.dto.user.UserDto;
import org.acme.domain.model.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public interface UserApplicationMapper {
    UserDto toDto(User user);
    User toDomain(UserDto dto);
}
