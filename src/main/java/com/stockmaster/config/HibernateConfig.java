package com.stockmaster.config;

import com.stockmaster.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Configuration Hibernate / JPA.
 */
public class HibernateConfig {

    private static final Logger logger = LoggerFactory.getLogger(HibernateConfig.class);

    private final SessionFactory sessionFactory;
    private final StandardServiceRegistry registry;

    public HibernateConfig(DatabaseConfig databaseConfig) {
        this.registry = buildServiceRegistry(databaseConfig);
        this.sessionFactory = buildSessionFactory();
        logger.info("SessionFactory Hibernate créé");
    }

    private StandardServiceRegistry buildServiceRegistry(DatabaseConfig databaseConfig) {
        Properties settings = new Properties();
        settings.put(Environment.DATASOURCE, databaseConfig.getDataSource());
        settings.put(Environment.DIALECT, resolveDialect(databaseConfig.getDriverClassName()));
        settings.put(Environment.SHOW_SQL, "false");
        settings.put(Environment.FORMAT_SQL, "true");
        settings.put(Environment.HBM2DDL_AUTO, "update");
        settings.put(Environment.CURRENT_SESSION_CONTEXT_CLASS, "thread");
        settings.put(Environment.USE_SECOND_LEVEL_CACHE, "true");
        settings.put(Environment.USE_QUERY_CACHE, "true");
        settings.put(Environment.CACHE_REGION_FACTORY, "org.hibernate.cache.ehcache.SingletonEhCacheRegionFactory");

        return new StandardServiceRegistryBuilder()
                .applySettings(settings)
                .build();
    }

    private String resolveDialect(String driverClassName) {
        return switch (driverClassName) {
            case "org.postgresql.Driver" -> "org.hibernate.dialect.PostgreSQLDialect";
            case "com.mysql.cj.jdbc.Driver" -> "org.hibernate.dialect.MySQLDialect";
            case "org.h2.Driver" -> "org.hibernate.dialect.H2Dialect";
            default -> "org.hibernate.dialect.H2Dialect";
        };
    }

    private SessionFactory buildSessionFactory() {
        try {
            MetadataSources metadataSources = new MetadataSources(registry);

            // Entités du modèle
            metadataSources.addAnnotatedClass(User.class);
            metadataSources.addAnnotatedClass(Role.class);
            metadataSources.addAnnotatedClass(Permission.class);
            metadataSources.addAnnotatedClass(Product.class);
            metadataSources.addAnnotatedClass(Category.class);
            metadataSources.addAnnotatedClass(Supplier.class);
            metadataSources.addAnnotatedClass(Customer.class);
            metadataSources.addAnnotatedClass(Purchase.class);
            metadataSources.addAnnotatedClass(PurchaseItem.class);
            metadataSources.addAnnotatedClass(Sale.class);
            metadataSources.addAnnotatedClass(SaleItem.class);
            metadataSources.addAnnotatedClass(Payment.class);
            metadataSources.addAnnotatedClass(StockMovement.class);
            metadataSources.addAnnotatedClass(AuditLog.class);

            return metadataSources.buildMetadata().buildSessionFactory();
        } catch (Exception e) {
            StandardServiceRegistryBuilder.destroy(registry);
            logger.error("Erreur lors de la création du SessionFactory", e);
            throw new RuntimeException("Impossible d'initialiser Hibernate", e);
        }
    }

    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public void initialize() {
        // Force initialization by getting session factory
        getSessionFactory();
        logger.info("Hibernate initialisé");
    }

    public void close() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
        }
        logger.info("Hibernate fermé");
    }
}