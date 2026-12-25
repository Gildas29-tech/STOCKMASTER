package com.stockmaster.service;

import com.stockmaster.model.BaseEntity;
import com.stockmaster.repository.BaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * Service de base avec opérations CRUD génériques.
 */
public abstract class BaseService<T extends BaseEntity, ID extends Serializable, R extends BaseRepository<T, ID>> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final R repository;

    public BaseService(R repository) {
        this.repository = repository;
    }

    public T save(T entity) {
        logger.debug("Sauvegarde de l'entité : {}", entity.getClass().getSimpleName());
        return repository.save(entity);
    }

    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    public List<T> findAll(int firstResult, int maxResults) {
        return repository.findAll(firstResult, maxResults);
    }

    public long count() {
        return repository.count();
    }

    public void deleteById(ID id) {
        logger.debug("Suppression de l'entité {} avec id : {}", entityClass().getSimpleName(), id);
        repository.deleteById(id);
    }

    public void hardDeleteById(ID id) {
        repository.hardDeleteById(id);
    }

    public boolean existsById(ID id) {
        return repository.existsById(id);
    }

    protected abstract Class<T> entityClass();
}