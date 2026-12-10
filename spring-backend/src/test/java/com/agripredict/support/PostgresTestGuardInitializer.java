package com.agripredict.support;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fail-fast guard for the PostgreSQL integration-test profile.
 *
 * <p>It runs as a context initializer (before the context is refreshed, and
 * therefore before Flyway) and is also invoked from the test
 * {@code FlywayMigrationStrategy} immediately before {@code migrate()}. The
 * datasource URL is validated as text before any connection is opened, so a
 * misconfigured profile cannot even connect to the development database.</p>
 */
public final class PostgresTestGuardInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    static final String EXPECTED_DATABASE = "sait_pyo_phaw_test";
    static final String EXPECTED_USER = "sait_pyo_phaw_test_user";
    static final int EXPECTED_PORT = 5432;

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        verify(context.getEnvironment());
    }

    /**
     * Verifies the resolved datasource targets exactly the dedicated test
     * database and role on loopback port 5432. Throws before any migration.
     */
    public static void verify(Environment environment) {
        String url = require(environment, "spring.datasource.url");
        String username = require(environment, "spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource password is not configured");
        }

        // Validate the URL as text before opening any connection.
        verifyUrl(url);
        if (!EXPECTED_USER.equals(username)) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource username is not " + EXPECTED_USER);
        }

        try (Connection connection = DriverManager.getConnection(url, username, password);
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(
                        "SELECT current_database(), current_user, "
                                + "host(inet_server_addr()), inet_server_port()")) {

            if (!resultSet.next()) {
                throw new IllegalStateException(
                        "PostgreSQL test guard: identity query returned no row");
            }

            String database = resultSet.getString(1);
            String user = resultSet.getString(2);
            String serverAddress = resultSet.getString(3);
            int serverPort = resultSet.getInt(4);

            if (!EXPECTED_DATABASE.equals(database)) {
                throw new IllegalStateException(
                        "PostgreSQL test guard: connected database is not " + EXPECTED_DATABASE);
            }
            if (!EXPECTED_USER.equals(user)) {
                throw new IllegalStateException(
                        "PostgreSQL test guard: connected role is not " + EXPECTED_USER);
            }
            if (serverPort != EXPECTED_PORT) {
                throw new IllegalStateException(
                        "PostgreSQL test guard: server port is not " + EXPECTED_PORT);
            }
            if (!isLoopback(serverAddress)) {
                throw new IllegalStateException(
                        "PostgreSQL test guard: server address is not loopback");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: unable to verify test database identity", ex);
        }
    }

    private static String require(Environment environment, String key) {
        String value = environment.getProperty(key);
        if (value == null || value.isBlank() || value.contains("${")) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: required property is missing: " + key);
        }
        return value;
    }

    private static void verifyUrl(String url) {
        if (!url.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource URL is not PostgreSQL");
        }

        URI uri;
        try {
            uri = URI.create(url.substring("jdbc:".length()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource URL is malformed", ex);
        }

        String host = uri.getHost();
        if (host == null || !isLoopbackHost(host)) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource host must be loopback");
        }
        if (uri.getPort() != EXPECTED_PORT) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource port must be " + EXPECTED_PORT);
        }
        if (!("/" + EXPECTED_DATABASE).equals(uri.getPath())) {
            throw new IllegalStateException(
                    "PostgreSQL test guard: datasource database must be " + EXPECTED_DATABASE);
        }
    }

    private static boolean isLoopbackHost(String host) {
        return "localhost".equals(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }

    private static boolean isLoopback(String address) {
        if (address == null) {
            return false;
        }
        String normalized = address.startsWith("[") && address.endsWith("]")
                ? address.substring(1, address.length() - 1)
                : address;
        try {
            return InetAddress.getByName(normalized).isLoopbackAddress();
        } catch (Exception ex) {
            return false;
        }
    }

    public PostgresTestGuardInitializer() {
    }
}
