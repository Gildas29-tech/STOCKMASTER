package com.stockmaster.repository;

import com.stockmaster.model.MovementType;
import com.stockmaster.model.Product;
import com.stockmaster.model.StockMovement;
import com.stockmaster.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des mouvements de stock.
 */
public class StockMovementRepository extends BaseRepository<StockMovement, Long> {

    public StockMovementRepository(SessionFactory sessionFactory) {
        super(sessionFactory, StockMovement.class);
    }

    public List<StockMovement> findByProduct(Product product) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where product = :product and deleted = false order by movementDate desc", StockMovement.class)
                        .setParameter("product", product)
                        .list()
        );
    }

    public List<StockMovement> findByProductAndDateRange(Product product, LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where product = :product and date(movementDate) between :start and :end and deleted = false order by movementDate desc", StockMovement.class)
                        .setParameter("product", product)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<StockMovement> findByType(MovementType type) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where movementType = :type and deleted = false order by movementDate desc", StockMovement.class)
                        .setParameter("type", type)
                        .list()
        );
    }

    public List<StockMovement> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where date(movementDate) between :start and :end and deleted = false order by movementDate desc", StockMovement.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<StockMovement> findByReference(String referenceType, Long referenceId) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where referenceType = :type and referenceId = :id and deleted = false order by movementDate", StockMovement.class)
                        .setParameter("type", referenceType)
                        .setParameter("id", referenceId)
                        .list()
        );
    }

    public List<StockMovement> findByUser(User user) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from StockMovement where user = :user and deleted = false order by movementDate desc", StockMovement.class)
                        .setParameter("user", user)
                        .list()
        );
    }

    public List<Object[]> getMovementsSummaryByType(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select movementType, count(*), sum(quantity) from StockMovement where date(movementDate) between :start and :end and deleted = false group by movementType", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<Object[]> getProductMovementsSummary(Long productId, LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select movementType, sum(quantity), sum(totalCost) from StockMovement where product.id = :productId and date(movementDate) between :start and :end and deleted = false group by movementType", Object[].class)
                        .setParameter("productId", productId)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public void recordMovement(StockMovement movement) {
        save(movement);
    }
}