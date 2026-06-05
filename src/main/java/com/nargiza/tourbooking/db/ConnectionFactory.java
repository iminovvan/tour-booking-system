package com.nargiza.tourbooking.db;

import com.nargiza.tourbooking.config.DatabaseProperties;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    public Connection createConnection(DatabaseProperties properties) {
        try {
            return DriverManager.getConnection(
                    properties.getUrl(),
                    properties.getUsername(),
                    properties.getPassword()
            );
        } catch (SQLException e) {
            throw new ConnectionPoolException("Failed to create database connection", e);
        }
    }
}
