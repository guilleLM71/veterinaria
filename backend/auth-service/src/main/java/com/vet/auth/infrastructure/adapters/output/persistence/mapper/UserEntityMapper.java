package com.vet.auth.infrastructure.adapters.output.persistence.mapper;

import com.vet.auth.domain.model.UserDomain;
import com.vet.auth.domain.model.Role;
import com.vet.auth.infrastructure.adapters.output.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserEntityMapper {
    UserEntityMapper INSTANCE = Mappers.getMapper(UserEntityMapper.class);

    @Mapping(target = "role", source = "role.name", qualifiedByName = "stringToRole")
    UserDomain toDomain(UserEntity entity);

    @Mapping(target = "role", ignore = true)
    UserEntity toEntity(UserDomain domain);

    @Named("stringToRole")
    default Role stringToRole(String name) {
        if (name == null) return null;
        return Role.valueOf(name.toUpperCase());
    }
}
