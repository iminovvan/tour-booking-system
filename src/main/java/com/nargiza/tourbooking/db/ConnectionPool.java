package com.nargiza.tourbooking.db;

import com.nargiza.tourbooking.config.DatabaseProperties;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionPool {
    private final BlockingQueue<Connection> availableConnections;
    private final Set<Connection> borrowedConnections;
    private final List<Connection> allConnections;
    private final ConnectionFactory connectionFactory;
    private final DatabaseProperties databaseProperties;

    public ConnectionPool(ConnectionFactory connectionFactory, DatabaseProperties databaseProperties) {
        // ArrayBlockingQueue is thread-safe and allows threads to wait when no connections are available.
        this.availableConnections = new ArrayBlockingQueue<>(databaseProperties.getPoolSize());
        // ArrayList is sufficient because we only add connections and iterate over them.
        this.allConnections = new ArrayList<>();
        this.connectionFactory = connectionFactory;
        this.databaseProperties = databaseProperties;
        // A Set guarantees that the same connection cannot appear twice.
        // ConcurrentHashMap allows borrow and return connections simultaneously.
        this.borrowedConnections = ConcurrentHashMap.newKeySet();
        initializePool();
    }

    private void initializePool() {
        for (int i = 0; i < databaseProperties.getPoolSize(); i++) {
            Connection connection = connectionFactory.createConnection(databaseProperties);
            availableConnections.add(connection);
            allConnections.add(connection);
        }
    }

    public Connection getConnection() {
        try {
            Connection connection = availableConnections.take();
            borrowedConnections.add(connection);
            return connection;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConnectionPoolException("Failed to take connection from pool", e);
        }
    }

    public void releaseConnection(Connection connection) {
        if (connection == null) {
            throw new ConnectionPoolException("Connection must not be null");
        }

        if (!allConnections.contains(connection)) {
            throw new ConnectionPoolException("Connection does not belong to this pool");
        }

        if (!borrowedConnections.remove(connection)) {
            throw new ConnectionPoolException("Connection was not borrowed from this pool");
        }

        try {
            availableConnections.add(connection);
        } catch (IllegalStateException e) {
            borrowedConnections.add(connection);
            throw new ConnectionPoolException("Failed to release connection", e);
        }
    }

    public void close() {
        for (Connection connection : allConnections) {
            try {
                connection.close();
            } catch (SQLException e) {
                throw new ConnectionPoolException("Failed to close the connection", e);
            }
        }
    }
}
