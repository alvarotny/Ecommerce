package com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.port.outbound.PaymentRepository;
import com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence.entity.PaymentJpaEntity;
import com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence.mapper.PaymentPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPaymentRepository implements PaymentRepository {

    private final SpringDataPaymentRepository springDataRepository;

    public JpaPaymentRepository(SpringDataPaymentRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentJpaEntity entity = PaymentPersistenceMapper.toEntity(payment);
        PaymentJpaEntity saved = springDataRepository.save(entity);
        return PaymentPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Payment> findByOrderId(UUID orderId) {
        return springDataRepository.findByOrderId(orderId)
                .map(PaymentPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByOrderId(UUID orderId) {
        return springDataRepository.existsByOrderId(orderId);
    }
}
