package com.stockmaster.service;

import com.stockmaster.model.Category;
import com.stockmaster.repository.CategoryRepository;
import com.stockmaster.service.AuditLogService;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des catégories.
 */
public class CategoryService extends BaseService<Category, Long, CategoryRepository> {

    private final AuditLogService auditLogService;

    public CategoryService(CategoryRepository categoryRepository, AuditLogService auditLogService) {
        super(categoryRepository);
        this.auditLogService = auditLogService;
    }

    public Category createCategory(String code, String name, String description, Category parent) {
        if (repository.findByCode(code).isPresent()) {
            throw new IllegalArgumentException("Ce code de catégorie existe déjà");
        }
        if (repository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Ce nom de catégorie existe déjà");
        }

        Category category = new Category();
        category.setCode(code);
        category.setName(name);
        category.setDescription(description);
        category.setParent(parent);

        Category saved = save(category);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Catégorie créée");
        return saved;
    }

    public Category updateCategory(Category category, String name, String description, Category parent) {
        if (parent != null && parent.getId().equals(category.getId())) {
            throw new IllegalArgumentException("Une catégorie ne peut pas être sa propre parente");
        }
        // Vérifier les cycles
        if (parent != null && wouldCreateCycle(category, parent)) {
            throw new IllegalArgumentException("Cette modification créerait une boucle dans la hiérarchie");
        }

        category.setName(name);
        category.setDescription(description);
        category.setParent(parent);

        Category saved = save(category);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Catégorie modifiée");
        return saved;
    }

    private boolean wouldCreateCycle(Category category, Category newParent) {
        Category current = newParent;
        while (current != null) {
            if (current.getId().equals(category.getId())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    public void deleteCategory(Long categoryId) {
        Category category = findById(categoryId).orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée"));

        if (repository.hasChildren(categoryId)) {
            throw new IllegalStateException("Impossible de supprimer : cette catégorie a des sous-catégories");
        }
        if (repository.hasProducts(categoryId)) {
            throw new IllegalStateException("Impossible de supprimer : cette catégorie a des produits associés");
        }

        deleteById(categoryId);
        auditLogService.log(category, AuditLogService.getActionForDelete(), "Catégorie supprimée");
    }

    public List<Category> getRootCategories() {
        return repository.findRootCategories();
    }

    public List<Category> getChildren(Long parentId) {
        return repository.findChildren(parentId);
    }

    public List<Category> searchCategories(String query) {
        return repository.search(query);
    }

    public List<Category> getCategoryTree() {
        List<Category> roots = getRootCategories();
        loadChildrenRecursive(roots);
        return roots;
    }

    private void loadChildrenRecursive(List<Category> categories) {
        for (Category cat : categories) {
            List<Category> children = getChildren(cat.getId());
            cat.getChildren().addAll(children);
            if (!children.isEmpty()) {
                loadChildrenRecursive(children);
            }
        }
    }

    @Override
    protected Class<Category> entityClass() {
        return Category.class;
    }
}