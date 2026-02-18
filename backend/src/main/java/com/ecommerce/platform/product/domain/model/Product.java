package com.ecommerce.platform.product.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Product {

    private UUID id;
    private UUID categoryId;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private int stockQuantity;
    private String imageUrl;
    private ProductStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Enrichment fields (nullable – populated from external catalogue data)
    private String brand;
    private String sku;
    private BigDecimal weight;
    private String dimensions;          // JSON string
    private String warrantyInformation;
    private String shippingInformation;
    private String returnPolicy;
    private BigDecimal rating;
    private String reviews;             // JSON array string
    private String barcode;
    private String images;              // JSON array string of image URLs

    private Product() {
    }

    public static Product create(UUID categoryId, String name, String slug,
                                 String description, BigDecimal price,
                                 int stockQuantity, String imageUrl) {
        Product product = new Product();
        product.categoryId = categoryId;
        product.name = name;
        product.slug = slug;
        product.description = description;
        product.price = price;
        product.stockQuantity = stockQuantity;
        product.imageUrl = imageUrl;
        product.status = ProductStatus.ACTIVE;
        return product;
    }

    /** Used when importing a product from an external source (e.g. MercadoLibre).
     *  Sets the enrichment fields that are available at import time. */
    public static Product createEnriched(UUID categoryId, String name, String slug,
                                         String description, BigDecimal price,
                                         int stockQuantity, String imageUrl,
                                         String brand, String images) {
        Product product = new Product();
        product.categoryId = categoryId;
        product.name = name;
        product.slug = slug;
        product.description = description;
        product.price = price;
        product.stockQuantity = stockQuantity;
        product.imageUrl = imageUrl;
        product.status = ProductStatus.ACTIVE;
        product.brand = brand;
        product.images = images;
        return product;
    }

    public static Product reconstitute(UUID id, UUID categoryId, String name, String slug,
                                       String description, BigDecimal price, int stockQuantity,
                                       String imageUrl, ProductStatus status,
                                       LocalDateTime createdAt, LocalDateTime updatedAt,
                                       String brand, String sku, BigDecimal weight, String dimensions,
                                       String warrantyInformation, String shippingInformation,
                                       String returnPolicy, BigDecimal rating, String reviews,
                                       String barcode, String images) {
        Product product = new Product();
        product.id = id;
        product.categoryId = categoryId;
        product.name = name;
        product.slug = slug;
        product.description = description;
        product.price = price;
        product.stockQuantity = stockQuantity;
        product.imageUrl = imageUrl;
        product.status = status;
        product.createdAt = createdAt;
        product.updatedAt = updatedAt;
        product.brand = brand;
        product.sku = sku;
        product.weight = weight;
        product.dimensions = dimensions;
        product.warrantyInformation = warrantyInformation;
        product.shippingInformation = shippingInformation;
        product.returnPolicy = returnPolicy;
        product.rating = rating;
        product.reviews = reviews;
        product.barcode = barcode;
        product.images = images;
        return product;
    }

    public boolean isAvailable() {
        return status == ProductStatus.ACTIVE && stockQuantity > 0;
    }

    public boolean hasStock() {
        return stockQuantity > 0;
    }

    public UUID getId() { return id; }
    public UUID getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getImageUrl() { return imageUrl; }
    public ProductStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getBrand() { return brand; }
    public String getSku() { return sku; }
    public BigDecimal getWeight() { return weight; }
    public String getDimensions() { return dimensions; }
    public String getWarrantyInformation() { return warrantyInformation; }
    public String getShippingInformation() { return shippingInformation; }
    public String getReturnPolicy() { return returnPolicy; }
    public BigDecimal getRating() { return rating; }
    public String getReviews() { return reviews; }
    public String getBarcode() { return barcode; }
    public String getImages() { return images; }
}
