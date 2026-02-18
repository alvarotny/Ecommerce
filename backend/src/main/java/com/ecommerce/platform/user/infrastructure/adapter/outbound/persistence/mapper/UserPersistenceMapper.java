package com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.mapper;

import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.model.UserRole;
import com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.entity.UserJpaEntity;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static UserJpaEntity toJpaEntity(User domain) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(domain.getId());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setFirstName(domain.getFirstName());
        entity.setLastName(domain.getLastName());
        entity.setRole(domain.getRole().name());
        entity.setActive(domain.isActive());
        return entity;
    }

    public static User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getFirstName(),
                entity.getLastName(),
                UserRole.valueOf(entity.getRole()),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
