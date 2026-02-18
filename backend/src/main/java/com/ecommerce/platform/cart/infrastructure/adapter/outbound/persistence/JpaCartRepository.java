package com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.cart.domain.model.Cart;
import com.ecommerce.platform.cart.domain.model.CartItem;
import com.ecommerce.platform.cart.domain.port.outbound.CartRepository;
import com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence.entity.CartItemJpaEntity;
import com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence.entity.CartJpaEntity;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.SpringDataProductRepository;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.entity.ProductJpaEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class JpaCartRepository implements CartRepository {

    private final SpringDataCartRepository cartRepo;
    private final SpringDataCartItemRepository cartItemRepo;
    private final SpringDataProductRepository productRepo;

    public JpaCartRepository(SpringDataCartRepository cartRepo,
                             SpringDataCartItemRepository cartItemRepo,
                             SpringDataProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.cartItemRepo = cartItemRepo;
        this.productRepo = productRepo;
    }

    @Override
    public Optional<Cart> findByUserId(UUID userId) {
        return cartRepo.findByUserId(userId)
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public Cart save(Cart cart) {
        CartJpaEntity entity = new CartJpaEntity();
        entity.setUserId(cart.getUserId());
        CartJpaEntity saved = cartRepo.save(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional
    public void addItem(UUID cartId, UUID productId, String productName,
                        String productImageUrl, int quantity, BigDecimal unitPrice) {
        CartJpaEntity cart = cartRepo.getReferenceById(cartId);
        CartItemJpaEntity item = new CartItemJpaEntity();
        item.setCart(cart);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        cartItemRepo.save(item);
    }

    @Override
    @Transactional
    public void updateItemQuantity(UUID itemId, int quantity) {
        cartItemRepo.findById(itemId).ifPresent(item -> {
            item.setQuantity(quantity);
            cartItemRepo.save(item);
        });
    }

    @Override
    @Transactional
    public void removeItem(UUID itemId) {
        cartItemRepo.deleteById(itemId);
    }

    @Override
    @Transactional
    public void clearItems(UUID cartId) {
        cartItemRepo.deleteAllByCartId(cartId);
    }

    private Cart toDomain(CartJpaEntity entity) {
        List<UUID> productIds = entity.getItems().stream()
                .map(CartItemJpaEntity::getProductId)
                .toList();

        Map<UUID, ProductJpaEntity> productsById = productIds.isEmpty()
                ? Map.of()
                : productRepo.findAllById(productIds).stream()
                        .collect(Collectors.toMap(ProductJpaEntity::getId, Function.identity()));

        List<CartItem> items = entity.getItems().stream()
                .map(itemEntity -> {
                    ProductJpaEntity product = productsById.get(itemEntity.getProductId());
                    String name = product != null ? product.getName() : "Unknown Product";
                    String imageUrl = product != null ? product.getImageUrl() : null;
                    return CartItem.reconstitute(
                            itemEntity.getId(),
                            entity.getId(),
                            itemEntity.getProductId(),
                            name,
                            imageUrl,
                            itemEntity.getQuantity(),
                            itemEntity.getUnitPrice(),
                            itemEntity.getCreatedAt(),
                            itemEntity.getUpdatedAt()
                    );
                })
                .toList();

        return Cart.reconstitute(
                entity.getId(),
                entity.getUserId(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
