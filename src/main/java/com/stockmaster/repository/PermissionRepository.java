package com.stockmaster.repository;

import com.stockmaster.model.Permission;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des permissions.
 */
public class PermissionRepository extends BaseRepository<Permission, Long> {

    public PermissionRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Permission.class);
    }

    public Optional<Permission> findByName(String name) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Permission where name = :name and deleted = false", Permission.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    public List<Permission> findByResource(String resource) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Permission where resource = :resource and deleted = false order by action", Permission.class)
                        .setParameter("resource", resource)
                        .list()
        );
    }

    public List<Permission> findAllOrdered() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Permission where deleted = false order by resource, action", Permission.class)
                        .list()
        );
    }
}