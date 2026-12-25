package com.stockmaster.repository;

import com.stockmaster.model.Supplier;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des fournisseurs.
 */
public class SupplierRepository extends BaseRepository<Supplier, Long> {

    public SupplierRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Supplier.class);
    }

    public Optional<Supplier> findByName(String name) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Supplier where name = :name and deleted = false", Supplier.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    public Optional<Supplier> findByEmail(String email) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Supplier where email = :email and deleted = false", Supplier.class)
                        .setParameter("email", email)
                        .uniqueResultOptional()
        );
    }

    public List<Supplier> findActiveSuppliers() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Supplier where active = true and deleted = false order by name", Supplier.class)
                        .list()
        );
    }

    public List<Supplier> search(String query) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Supplier where (name like :q or contactName like :q or email like :q or phone like :q) and deleted = false order by name", Supplier.class)
                        .setParameter("q", "%" + query + "%")
                        .list()
        );
    }

    public List<Supplier> findWithPendingOrders() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select distinct s from Supplier s join s.purchases p where p.status in ('ORDERED', 'PARTIAL') and s.deleted = false order by s.name", Supplier.class)
                        .list()
        );
    }
}