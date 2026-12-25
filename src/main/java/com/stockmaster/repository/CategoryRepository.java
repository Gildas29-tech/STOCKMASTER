package com.stockmaster.repository;

import com.stockmaster.model.Category;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des catégories.
 */
public class CategoryRepository extends BaseRepository<Category, Long> {

    public CategoryRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Category.class);
    }

    public Optional<Category> findByCode(String code) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Category where code = :code and deleted = false", Category.class)
                        .setParameter("code", code)
                        .uniqueResultOptional()
        );
    }

    public Optional<Category> findByName(String name) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Category where name = :name and deleted = false", Category.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    public List<Category> findRootCategories() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Category where parent is null and deleted = false order by name", Category.class)
                        .list()
        );
    }

    public List<Category> findChildren(Long parentId) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Category where parent.id = :parentId and deleted = false order by name", Category.class)
                        .setParameter("parentId", parentId)
                        .list()
        );
    }

    public List<Category> findAllWithProductsCount() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select c, count(p) from Category c left join c.products p where c.deleted = false group by c order by c.name",
                                Object[].class)
                        .list()
                        .stream()
                        .map(arr -> {
                            Category c = (Category) arr[0];
                            c.getProducts().size(); // Force load count
                            return c;
                        })
                        .toList()
        );
    }

    public List<Category> search(String query) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Category where (name like :q or code like :q or description like :q) and deleted = false order by name", Category.class)
                        .setParameter("q", "%" + query + "%")
                        .list()
        );
    }

    public boolean hasChildren(Long categoryId) {
        return executeInTransactionResult(session -> {
            Long count = session.createQuery(
                            "select count(*) from Category where parent.id = :id and deleted = false", Long.class)
                    .setParameter("id", categoryId)
                    .uniqueResult();
            return count != null && count > 0;
        });
    }

    public boolean hasProducts(Long categoryId) {
        return executeInTransactionResult(session -> {
            Long count = session.createQuery(
                            "select count(*) from Product where category.id = :id and deleted = false", Long.class)
                    .setParameter("id", categoryId)
                    .uniqueResult();
            return count != null && count > 0;
        });
    }
}