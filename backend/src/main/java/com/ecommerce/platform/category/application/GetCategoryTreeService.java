package com.ecommerce.platform.category.application;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.GetCategoryTreeUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class GetCategoryTreeService implements GetCategoryTreeUseCase {

    private final CategoryRepository categoryRepository;

    public GetCategoryTreeService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<CategoryTreeNode> getTree() {
        List<Category> allCategories = categoryRepository.findAllActive();
        Map<UUID, List<Category>> childrenByParentId = groupByParentId(allCategories);
        List<Category> rootCategories = filterRootCategories(allCategories);

        return buildTreeNodes(rootCategories, childrenByParentId);
    }

    private Map<UUID, List<Category>> groupByParentId(List<Category> categories) {
        return categories.stream()
                .filter(category -> category.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId));
    }

    private List<Category> filterRootCategories(List<Category> categories) {
        return categories.stream()
                .filter(Category::isRoot)
                .toList();
    }

    private List<CategoryTreeNode> buildTreeNodes(List<Category> categories,
                                                  Map<UUID, List<Category>> childrenByParentId) {
        return categories.stream()
                .map(category -> buildSingleNode(category, childrenByParentId))
                .toList();
    }

    private CategoryTreeNode buildSingleNode(Category category,
                                             Map<UUID, List<Category>> childrenByParentId) {
        List<Category> children = childrenByParentId.getOrDefault(category.getId(), List.of());
        List<CategoryTreeNode> childNodes = buildTreeNodes(children, childrenByParentId);
        return new CategoryTreeNode(category, childNodes);
    }
}
