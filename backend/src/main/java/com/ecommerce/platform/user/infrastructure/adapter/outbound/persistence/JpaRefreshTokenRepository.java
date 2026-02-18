package com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.user.domain.model.RefreshToken;
import com.ecommerce.platform.user.domain.port.outbound.RefreshTokenRepository;
import com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.entity.RefreshTokenJpaEntity;
import com.ecommerce.platform.user.infrastructure.adapter.outbound.persistence.mapper.RefreshTokenPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class JpaRefreshTokenRepository implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository springDataRepo;

    public JpaRefreshTokenRepository(SpringDataRefreshTokenRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenJpaEntity entity = RefreshTokenPersistenceMapper.toJpaEntity(refreshToken);
        RefreshTokenJpaEntity savedEntity = springDataRepo.save(entity);
        return RefreshTokenPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return springDataRepo.findByToken(token)
                .map(RefreshTokenPersistenceMapper::toDomain);
    }

    @Override
    public void revokeAllByUserId(UUID userId) {
        springDataRepo.revokeAllByUserId(userId);
    }
}
