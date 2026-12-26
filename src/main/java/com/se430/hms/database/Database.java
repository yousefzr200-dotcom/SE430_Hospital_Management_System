package com.se430.hms.database;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Owns the SQLite connection, creates the schema and runs parameterised SQL. */
public class Database implements AutoCloseable {

    private static final String SCHEMA = "schema.sql";

    private final Connection connection;

    private Database(String url) {
        connection = connect(url);
        try {
            execute("PRAGMA foreign_keys = ON");
            createSchema();
        } catch (SQLException e) {
            close();
            throw new DataAccessException("The database could not be opened", e);
        }
    }

    /** Opens the database file, creating it and its folder when they do not exist. */
    public static Database open(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
        } catch (IOException e) {
            throw new DataAccessException("The database folder could not be created", e);
        }
        return new Database("jdbc:sqlite:" + file);
    }

    /** Opens a private database that disappears when it is closed. */
    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) {
        try (PreparedStatement statement = prepare(sql, parameters);
             ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) {
                result.add(mapper.map(rows));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("The data could not be read from the database", e);
        }
    }

    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... parameters) {
        return query(sql, mapper, parameters).stream().findFirst();
    }

    /** Runs a query whose result is a single number, such as {@code SELECT COUNT(*)}. */
    public long queryNumber(String sql, Object... parameters) {
        return query(sql, row -> row.getLong(1), parameters).getFirst();
    }

    /** Inserts one row and returns its generated id. */
    public long insert(String sql, Object... parameters) {
        update(sql, parameters);
        return queryNumber("SELECT last_insert_rowid()");
    }

    public void update(String sql, Object... parameters) {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("The data could not be saved to the database", e);
        }
    }

    /** Runs all changes made by {@code work} together, or none of them if it fails. */
    public void inTransaction(Runnable work) {
        update("BEGIN");
        try {
            work.run();
            update("COMMIT");
        } catch (RuntimeException e) {
            update("ROLLBACK");
            throw e;
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DataAccessException("The database could not be closed", e);
        }
    }

    private static Connection connect(String url) {
        try {
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new DataAccessException("The database could not be opened", e);
        }
    }

    private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, SqlTypes.toSql(parameters[i]));
        }
        return statement;
    }

    private void createSchema() throws SQLException {
        for (String command : readSchema().split(";")) {
            if (!command.isBlank()) {
                execute(command);
            }
        }
    }

    private void execute(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static String readSchema() {
        try (InputStream schema = Database.class.getResourceAsStream(SCHEMA)) {
            return new String(schema.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
