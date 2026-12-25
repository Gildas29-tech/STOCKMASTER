package com.stockmaster.repository;

import com.stockmaster.model.AuditAction;
import com.stockmaster.model.AuditLog;
import com.stockmaster.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des journaux d'audit.
 */
public class AuditLogRepository extends BaseRepository<AuditLog, Long> {

    public AuditLogRepository(SessionFactory sessionFactory) {
        super(sessionFactory, AuditLog.class);
    }

    public List<AuditLog> findByUser(User user) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from AuditLog where user = :user order by actionDate desc", AuditLog.class)
                        .setParameter("user", user)
                        .list()
        );
    }

    public List<AuditLog> findByEntity(String entityName, Long entityId) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from AuditLog where entityName = :entityName and entityId = :entityId order by actionDate desc", AuditLog.class)
                        .setParameter("entityName", entityName)
                        .setParameter("entityId", entityId)
                        .list()
        );
    }

    public List<AuditLog> findByAction(AuditAction action) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from AuditLog where action = :action order by actionDate desc", AuditLog.class)
                        .setParameter("action", action)
                        .list()
        );
    }

    public List<AuditLog> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from AuditLog where date(actionDate) between :start and :end order by actionDate desc", AuditLog.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<AuditLog> findRecent(int limit) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from AuditLog order by actionDate desc", AuditLog.class)
                        .setMaxResults(limit)
                        .list()
        );
    }

    public List<Object[]> getActionSummary(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select action, count(*) from AuditLog where date(actionDate) between :start and :end group by action order by count(*) desc", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<Object[]> getUserActivitySummary(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select user, action, count(*) from AuditLog where date(actionDate) between :start and :end and user is not null group by user, action order by user, count(*) desc", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public void log(AuditLog auditLog) {
        save(auditLog);
    }

    public void cleanupOldLogs(int daysToKeep) {
        executeInTransaction(session -> {
            LocalDateTime cutoff = LocalDateTime.now().minusDays(daysToKeep);
            session.createMutationQuery(
                            "delete from AuditLog where actionDate < :cutoff")
                    .setParameter("cutoff", cutoff)
                    .executeUpdate();
        });
    }
}