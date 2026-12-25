package com.stockmaster.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration de la base de données avec pool de connexions HikariCP.
 */
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    private final HikariDataSource dataSource;
    private final String driverClassName;
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConfig() {
        Properties props = loadProperties();
        this.driverClassName = props.getProperty("db.driver", "org.h2.Driver");
        this.url = props.getProperty("db.url", "jdbc:h2:file:./data/stockmaster;DB_CLOSE_DELAY=-1");
        this.username = props.getProperty("db.username", "sa");
        this.password = props.getProperty("db.password", "");

        HikariConfig config = new HikariConfig();
        config.setDriverClassName(driverClassName);
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setIdleTimeout(300000);
        config.setConnectionTimeout(20000);
        config.setMaxLifetime(1200000);
        config.setPoolName("StockMaster-HikariCP");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        this.dataSource = new HikariDataSource(config);
        logger.info("Pool de connexions initialisé : {}", url);
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                logger.warn("Fichier database.properties non trouvé, utilisation des valeurs par défaut");
            }
        } catch (IOException e) {
            logger.warn("Impossible de charger database.properties : {}", e.getMessage());
        }
        return props;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Pool de connexions fermé");
        }
    }
}