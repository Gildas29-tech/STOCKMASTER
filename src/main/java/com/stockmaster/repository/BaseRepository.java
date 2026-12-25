package com.stockmaster.repository;

import com.stockmaster.model.BaseEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Repository de base avec opérations CRUD génériques.
 */
public abstract class BaseRepository<T extends BaseEntity, ID extends Serializable> {

    private static final Logger logger = LoggerFactory.getLogger(BaseRepository.class);

    protected final SessionFactory sessionFactory;
    protected final Class<T> entityClass;

    public BaseRepository(SessionFactory sessionFactory, Class<T> entityClass) {
        this.sessionFactory = sessionFactory;
        this.entityClass = entityClass;
    }

    protected Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    protected void executeInTransaction(Consumer<Session> action) {
        Session session = getSession();
        session.beginTransaction();
        try {
            action.accept(session);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            logger.error("Erreur transaction", e);
            throw new RuntimeException("Erreur de base de données", e);
        }
    }

    protected <R> R executeInTransactionResult(java.util.function.Function<Session, R> function) {
        Session session = getSession();
        session.beginTransaction();
        try {
            R result = function.apply(session);
            session.getTransaction().commit();
            return result;
        } catch (Exception e) {
            session.getTransaction().rollback();
            logger.error("Erreur transaction", e);
            throw new RuntimeException("Erreur de base de données", e);
        }
    }

    public T save(T entity) {
        executeInTransaction(session -> {
            if (entity.getId() == null) {
                session.persist(entity);
            } else {
                session.merge(entity);
            }
        });
        return entity;
    }

    public Optional<T> findById(ID id) {
        return executeInTransactionResult(session -> Optional.ofNullable(session.get(entityClass, id)));
    }

    public List<T> findAll() {
        return executeInTransactionResult(session ->
                session.createQuery("from " + entityClass.getSimpleName() + " where deleted = false", entityClass)
                        .list()
        );
    }

    public List<T> findAll(int firstResult, int maxResults) {
        return executeInTransactionResult(session ->
                session.createQuery("from " + entityClass.getSimpleName() + " where deleted = false", entityClass)
                        .setFirstResult(firstResult)
                        .setMaxResults(maxResults)
                        .list()
        );
    }

    public long count() {
        return executeInTransactionResult(session ->
                session.createQuery("select count(*) from " + entityClass.getSimpleName() + " where deleted = false", Long.class)
                        .uniqueResult()
        );
    }

    public void deleteById(ID id) {
        executeInTransaction(session -> {
            T entity = session.get(entityClass, id);
            if (entity != null) {
                entity.markDeleted();
                session.merge(entity);
            }
        });
    }

    public void hardDeleteById(ID id) {
        executeInTransaction(session -> {
            T entity = session.get(entityClass, id);
            if (entity != null) {
                session.remove(entity);
            }
        });
    }

    public boolean existsById(ID id) {
        return executeInTransactionResult(session -> {
            Long count = session.createQuery(
                            "select count(*) from " + entityClass.getSimpleName() + " where id = :id and deleted = false", Long.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return count != null && count > 0;
        });
    }

    protected Query<T> createQuery(String hql) {
        return getSession().createQuery(hql, entityClass);
    }
}