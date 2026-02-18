package com.ecommerce.platform.category.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Category {

    private UUID id;
    private UUID parentId;
    private String name;
    private String slug;
    private String description;
    private int displayOrder;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Category() {
    }

    public static Category create(String name, String slug, String description,
                                  UUID parentId, int displayOrder) {
        Category category = new Category();
        category.name = name;
        category.slug = slug;
        category.description = description;
        category.parentId = parentId;
        category.displayOrder = displayOrder;
        category.active = true;
        return category;
    }

    public static Category reconstitute(UUID id, UUID parentId, String name, String slug,
                                        String description, int displayOrder, boolean active,
                                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        Category category = new Category();
        category.id = id;
        category.parentId = parentId;
        category.name = name;
        category.slug = slug;
        category.description = description;
        category.displayOrder = displayOrder;
        category.active = active;
        category.createdAt = createdAt;
        category.updatedAt = updatedAt;
        return category;
    }

    public UUID getId() { return id; }
    public UUID getParentId() { return parentId; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
    public int getDisplayOrder() { return displayOrder; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public boolean isRoot() {
        return parentId == null;
    }
}
