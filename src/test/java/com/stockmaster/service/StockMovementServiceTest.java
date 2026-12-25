package com.stockmaster.service;

import com.stockmaster.model.MovementType;
import com.stockmaster.model.Product;
import com.stockmaster.model.StockMovement;
import com.stockmaster.repository.ProductRepository;
import com.stockmaster.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class StockMovementServiceTest {

    private StockMovementRepository movementRepository;
    private ProductRepository productRepository;
    private AuditLogService auditLogService;
    private StockMovementService service;
    private Product product;

    @BeforeEach
    void setUp() {
        movementRepository = mock(StockMovementRepository.class);
        productRepository = mock(ProductRepository.class);
        auditLogService = mock(AuditLogService.class);
        service = new StockMovementService(movementRepository, productRepository, auditLogService);

        product = new Product();
        product.setQuantityInStock(10);
        product.setPurchasePrice(new BigDecimal("5.00"));
    }

    @Test
    void recordInitialStockUpdatesProductAndMovement() {
        service.recordInitialStock(product, 25, null);

        assertEquals(25, product.getQuantityInStock());
        verify(productRepository).save(product);

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).recordMovement(captor.capture());
        StockMovement movement = captor.getValue();
        assertEquals(MovementType.INITIAL_STOCK, movement.getMovementType());
        assertEquals(10, movement.getQuantityBefore());
        assertEquals(25, movement.getQuantityAfter());
    }

    @Test
    void recordInventoryUpdatesToCountedQuantity() {
        service.recordInventory(product, 7, null);

        assertEquals(7, product.getQuantityInStock());
        verify(productRepository).save(product);

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).recordMovement(captor.capture());
        StockMovement movement = captor.getValue();
        assertEquals(MovementType.ADJUSTMENT_OUT, movement.getMovementType());
        assertEquals(3, movement.getQuantity());
    }

    @Test
    void recordLossClampsQuantityAtZero() {
        service.recordLoss(product, 15, "Casse", null);

        assertEquals(0, product.getQuantityInStock());
        verify(productRepository).save(product);

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).recordMovement(captor.capture());
        StockMovement movement = captor.getValue();
        assertEquals(MovementType.LOSS, movement.getMovementType());
        assertEquals(10, movement.getQuantity());
        assertEquals(10, movement.getQuantityBefore());
        assertEquals(0, movement.getQuantityAfter());
    }

    @Test
    void recordDamagedUpdatesStock() {
        service.recordDamaged(product, 4, "Abime", null);

        assertEquals(6, product.getQuantityInStock());

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).recordMovement(captor.capture());
        assertEquals(MovementType.DAMAGED, captor.getValue().getMovementType());
    }

    @Test
    void recordExpiredUpdatesStock() {
        service.recordExpired(product, 3, "Perime", null);

        assertEquals(7, product.getQuantityInStock());

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).recordMovement(captor.capture());
        assertEquals(MovementType.EXPIRED, captor.getValue().getMovementType());
    }
}
