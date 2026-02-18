package com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.entity.UserJpaEntity;
import com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.mapper.UserPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository springDataRepo;

    public JpaUserRepository(SpringDataUserRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = UserPersistenceMapper.toJpaEntity(user);
        UserJpaEntity savedEntity = springDataRepo.save(entity);
        return UserPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springDataRepo.findByEmail(email)
                .map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return springDataRepo.findById(id)
                .map(UserPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataRepo.existsByEmail(email);
    }
}
