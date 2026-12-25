package com.stockmaster.service;

import com.stockmaster.model.AuditAction;
import com.stockmaster.model.AuditLog;
import com.stockmaster.model.BaseEntity;
import com.stockmaster.model.User;
import com.stockmaster.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Service pour la gestion des journaux d'audit.
 */
public class AuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public static AuditAction getActionForCreate() {
        return AuditAction.CREATE;
    }

    public static AuditAction getActionForUpdate() {
        return AuditAction.UPDATE;
    }

    public static AuditAction getActionForDelete() {
        return AuditAction.DELETE;
    }

    public void log(User user, AuditAction action, String details) {
        log(user, action, null, null, details);
    }

    public void log(User user, AuditAction action, Object oldValues, Object newValues, String details) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action);
        log.setDetails(details);
        log.setActionDate(LocalDateTime.now());

        if (oldValues != null) {
            try {
                log.setOldValues(objectMapper.writeValueAsString(oldValues));
            } catch (Exception e) {
                logger.warn("Erreur sérialisation oldValues", e);
            }
        }
        if (newValues != null) {
            try {
                log.setNewValues(objectMapper.writeValueAsString(newValues));
            } catch (Exception e) {
                logger.warn("Erreur sérialisation newValues", e);
            }
        }

        auditLogRepository.log(log);
    }

    public void log(BaseEntity entity, AuditAction action, String details) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityName(entity.getClass().getSimpleName());
        log.setEntityId(entity.getId());
        log.setDetails(details);
        log.setActionDate(LocalDateTime.now());
        auditLogRepository.log(log);
    }

    public void log(String username, AuditAction action, String details) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setDetails(details + " (utilisateur: " + username + ")");
        log.setActionDate(LocalDateTime.now());
        auditLogRepository.log(log);
    }

    public void logEntityChange(User user, String entityName, Long entityId, AuditAction action, Object oldValues, Object newValues) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setEntityName(entityName);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setActionDate(LocalDateTime.now());

        try {
            if (oldValues != null) {
                log.setOldValues(objectMapper.writeValueAsString(oldValues));
            }
            if (newValues != null) {
                log.setNewValues(objectMapper.writeValueAsString(newValues));
            }
        } catch (Exception e) {
            logger.warn("Erreur sérialisation valeurs d'audit", e);
        }

        auditLogRepository.log(log);
    }
}