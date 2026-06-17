package com.vet.user.infrastructure.adapters.output.persistence.mapper;

import com.vet.user.domain.model.User;
import com.vet.user.infrastructure.adapters.output.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserEntityMapper {
    UserEntityMapper INSTANCE = Mappers.getMapper(UserEntityMapper.class);

    @Mapping(target = "role", expression = "java(mapRole(entity.getRoleId()))")
    User toDomain(UserEntity entity);

    @Mapping(target = "roleId", source = "role", qualifiedByName = "roleToId")
    UserEntity toEntity(User domain);

    default String mapRole(Long roleId) {
        if (roleId == null) return null;
        switch (roleId.intValue()) {
            case 1: return "ADMIN";
            case 2: return "VETERINARIO";
            case 3: return "RECEPCIONISTA";
            case 4: return "INVENTARIO";
            case 5: return "CLIENTE";
            default: return "CLIENTE";
        }
    }

    @org.mapstruct.Named("roleToId")
    default Long roleToId(String role) {
        if (role == null) return 5L;
        switch (role.toUpperCase()) {
            case "ADMIN": return 1L;
            case "VETERINARIO": return 2L;
            case "RECEPCIONISTA": return 3L;
            case "INVENTARIO": return 4L;
            default: return 5L;
        }
    }
}
