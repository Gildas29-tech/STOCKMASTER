package com.stockmaster.repository;

import com.stockmaster.model.Role;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des rôles.
 */
public class RoleRepository extends BaseRepository<Role, Long> {

    public RoleRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Role.class);
    }

    public Optional<Role> findByName(String name) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Role where name = :name and deleted = false", Role.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    public List<Role> findAllWithPermissions() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select distinct r from Role r left join fetch r.permissions where r.deleted = false order by r.name", Role.class)
                        .list()
        );
    }

    public List<Role> findActiveRoles() {
        return findAll();
    }
}