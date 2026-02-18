package com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.mapper;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.model.ProductStatus;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.entity.ProductJpaEntity;

public final class ProductPersistenceMapper {

    private ProductPersistenceMapper() {
    }

    public static ProductJpaEntity toJpaEntity(Product domain) {
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.setId(domain.getId());
        entity.setCategoryId(domain.getCategoryId());
        entity.setName(domain.getName());
        entity.setSlug(domain.getSlug());
        entity.setDescription(domain.getDescription());
        entity.setPrice(domain.getPrice());
        entity.setStockQuantity(domain.getStockQuantity());
        entity.setImageUrl(domain.getImageUrl());
        entity.setStatus(domain.getStatus().name());
        entity.setBrand(domain.getBrand());
        entity.setSku(domain.getSku());
        entity.setWeight(domain.getWeight());
        entity.setDimensions(domain.getDimensions());
        entity.setWarrantyInformation(domain.getWarrantyInformation());
        entity.setShippingInformation(domain.getShippingInformation());
        entity.setReturnPolicy(domain.getReturnPolicy());
        entity.setRating(domain.getRating());
        entity.setReviews(domain.getReviews());
        entity.setBarcode(domain.getBarcode());
        entity.setImages(domain.getImages());
        return entity;
    }

    public static Product toDomain(ProductJpaEntity entity) {
        return Product.reconstitute(
                entity.getId(),
                entity.getCategoryId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStockQuantity(),
                entity.getImageUrl(),
                ProductStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getBrand(),
                entity.getSku(),
                entity.getWeight(),
                entity.getDimensions(),
                entity.getWarrantyInformation(),
                entity.getShippingInformation(),
                entity.getReturnPolicy(),
                entity.getRating(),
                entity.getReviews(),
                entity.getBarcode(),
                entity.getImages()
        );
    }
}
