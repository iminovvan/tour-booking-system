package com.nargiza.tourbooking.db;

import com.nargiza.tourbooking.config.DatabaseProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConnectionPoolIntegrationTest {
    @Test
    void shouldGetConnectionFromPoolAndExecuteQuery() throws SQLException {
        DatabaseProperties databaseProperties = DatabaseProperties.load();
        ConnectionFactory connectionFactory = new ConnectionFactory();
        ConnectionPool connectionPool = new ConnectionPool(connectionFactory, databaseProperties);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement("SELECT 1");
                    ResultSet rs = ps.executeQuery()) {

                rs.next();
                int result = rs.getInt(1);
                Assertions.assertEquals(1, result);
            }
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
            connectionPool.close();
        }
    }
}
