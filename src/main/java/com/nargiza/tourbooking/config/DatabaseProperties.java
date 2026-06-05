package com.nargiza.tourbooking.config;

import com.nargiza.tourbooking.db.ConnectionPoolException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseProperties {
    private final String url;
    private final String username;
    private final String password;
    private final int poolSize;

    public DatabaseProperties(String url, String username, String password, int poolSize) {
        if(poolSize < 1) {
            throw new ConnectionPoolException("Pool size should be at least 1");
        }

        this.url = url;
        this.username = username;
        this.password = password;
        this.poolSize = poolSize;
    }

    public static DatabaseProperties load() {
        Properties properties = new Properties();

        try (InputStream inputStream = DatabaseProperties.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (inputStream == null) {
                throw new IllegalStateException("application.properties not found");
            }

            properties.load(inputStream);

            String url = properties.getProperty("db.url");
            String username = properties.getProperty("db.username");
            String password = properties.getProperty("db.password");
            int poolSize = Integer.parseInt(properties.getProperty("db.pool.size"));

            return new DatabaseProperties(url, username, password, poolSize);

        } catch (IOException e) {
            throw new IllegalStateException("Failed to load database properties", e);
        }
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

    public int getPoolSize() {
        return poolSize;
    }
}
