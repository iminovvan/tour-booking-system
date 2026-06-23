package com.nargiza.tourbooking.db;

import com.nargiza.tourbooking.config.DatabaseProperties;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    /**
     * Creates a new database connection using the provided database properties.
     *
     * @param properties the database configuration
     * @return a new database connection
     * @throws ConnectionPoolException if the connection cannot be created
     */
    public Connection createConnection(DatabaseProperties properties) {
        try {
            // Before creating connection Java must have PostgreSQL JDBC Driver available
            // It is later used by DriverManager to create a connection
            Class.forName("org.postgresql.Driver");

            return DriverManager.getConnection(properties.getUrl(), properties.getUsername(), properties.getPassword());
        } catch (ClassNotFoundException e) {
            throw new ConnectionPoolException("PostgreSQL JDBC driver not found", e);
        } catch (SQLException e) {
            throw new ConnectionPoolException("Failed to create database connection", e);
        }
    }
}
