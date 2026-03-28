package edu.university.erp.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connections using HikariCP connection pool
 * Handles both Auth DB and ERP DB
 */
public class DatabaseManager {
    
    private static HikariDataSource authDataSource;
    private static HikariDataSource erpDataSource;
    
    /**
     * Initialize both database connection pools
     */
    public static void initialize() {
        Properties props = loadProperties();
        
        // Initialize Auth DB connection pool
        HikariConfig authConfig = new HikariConfig();
        authConfig.setJdbcUrl(props.getProperty("auth.db.url"));
        authConfig.setUsername(props.getProperty("auth.db.username"));
        authConfig.setPassword(props.getProperty("auth.db.password"));
        authConfig.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxPoolSize", "10")));
        authConfig.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
        authConfig.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        authConfig.setPoolName("AuthDB-Pool");
        authDataSource = new HikariDataSource(authConfig);
        
        // Initialize ERP DB connection pool
        HikariConfig erpConfig = new HikariConfig();
        erpConfig.setJdbcUrl(props.getProperty("erp.db.url"));
        erpConfig.setUsername(props.getProperty("erp.db.username"));
        erpConfig.setPassword(props.getProperty("erp.db.password"));
        erpConfig.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxPoolSize", "10")));
        erpConfig.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
        erpConfig.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        erpConfig.setPoolName("ERPDB-Pool");
        erpDataSource = new HikariDataSource(erpConfig);
        
        System.out.println("Database connection pools initialized successfully");
    }
    
    /**
     * Get connection to Auth DB
     */
    public static Connection getAuthConnection() throws SQLException {
        if (authDataSource == null) {
            throw new SQLException("Auth database not initialized");
        }
        return authDataSource.getConnection();
    }
    
    /**
     * Get connection to ERP DB
     */
    public static Connection getERPConnection() throws SQLException {
        if (erpDataSource == null) {
            throw new SQLException("ERP database not initialized");
        }
        return erpDataSource.getConnection();
    }
    
    /**
     * Close both connection pools
     */
    public static void shutdown() {
        if (authDataSource != null && !authDataSource.isClosed()) {
            authDataSource.close();
        }
        if (erpDataSource != null && !erpDataSource.isClosed()) {
            erpDataSource.close();
        }
        System.out.println("Database connection pools closed");
    }
    
    /**
     * Load database properties from application.properties file
     */
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseManager.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                System.out.println("Unable to find application.properties, using defaults");
                setDefaultProperties(props);
                return props;
            }
            props.load(input);
        } catch (IOException e) {
            System.err.println("Error loading application.properties: " + e.getMessage());
            setDefaultProperties(props);
        }
        return props;
    }
    
    /**
     * Set default database properties if file not found
     */
    private static void setDefaultProperties(Properties props) {
        props.setProperty("auth.db.url", "jdbc:mysql://localhost:3306/auth_db");
        props.setProperty("auth.db.username", "root");
        props.setProperty("auth.db.password", "password");
        props.setProperty("erp.db.url", "jdbc:mysql://localhost:3306/erp_db");
        props.setProperty("erp.db.username", "root");
        props.setProperty("erp.db.password", "password");
        props.setProperty("db.pool.maxPoolSize", "10");
        props.setProperty("db.pool.minIdle", "2");
        props.setProperty("db.pool.connectionTimeout", "30000");
    }
}
