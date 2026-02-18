package com.ecommerce.platform.category.domain.port.inbound;

import com.ecommerce.platform.category.domain.model.Category;

import java.util.List;

public interface GetCategoryTreeUseCase {

    List<CategoryTreeNode> getTree();

    record CategoryTreeNode(Category category, List<CategoryTreeNode> children) {
    }
}
