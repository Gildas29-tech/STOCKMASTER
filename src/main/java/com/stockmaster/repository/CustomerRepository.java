package com.stockmaster.repository;

import com.stockmaster.model.Customer;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des clients.
 */
public class CustomerRepository extends BaseRepository<Customer, Long> {

    public CustomerRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Customer.class);
    }

    public Optional<Customer> findByCode(String code) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where code = :code and deleted = false", Customer.class)
                        .setParameter("code", code)
                        .uniqueResultOptional()
        );
    }

    public Optional<Customer> findByEmail(String email) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where email = :email and deleted = false", Customer.class)
                        .setParameter("email", email)
                        .uniqueResultOptional()
        );
    }

    public Optional<Customer> findByPhone(String phone) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where phone = :phone and deleted = false", Customer.class)
                        .setParameter("phone", phone)
                        .uniqueResultOptional()
        );
    }

    public List<Customer> findActiveCustomers() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where active = true and deleted = false order by firstName, lastName", Customer.class)
                        .list()
        );
    }

    public List<Customer> search(String query) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where (code like :q or firstName like :q or lastName like :q or email like :q or phone like :q) and deleted = false order by firstName, lastName", Customer.class)
                        .setParameter("q", "%" + query + "%")
                        .list()
        );
    }

    public List<Customer> findWithCreditBalance() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Customer where currentBalance > 0 and deleted = false order by currentBalance desc", Customer.class)
                        .list()
        );
    }

    public List<Customer> findTopCustomers(int limit) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select c from Customer c join c.sales s where c.deleted = false group by c order by sum(s.totalAmount) desc", Customer.class)
                        .setMaxResults(limit)
                        .list()
        );
    }

    public void updateBalance(Long customerId, java.math.BigDecimal amount) {
        executeInTransaction(session -> {
            Customer customer = session.get(Customer.class, customerId);
            if (customer != null) {
                customer.setCurrentBalance(customer.getCurrentBalance().add(amount));
                session.merge(customer);
            }
        });
    }
}