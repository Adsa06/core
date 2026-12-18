package io.github.adsa06.ormsql.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import io.github.adsa06.cbm.CustomBundleManager;
import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;
import io.github.adsa06.ormsql.repository.KeyValueRepositry;
import io.github.adsa06.ormsql.repository.SimpleRepository;
import io.github.adsa06.ormsql.repository.SingleRowRepositry;

public class Database {

    private String jdbc;
    private CustomBundleManager bundle;

    // Tengo q generar las tablas al generar el dao?
    public Database(String jdbc, Dialect dialect) throws SQLException {
        this.jdbc = jdbc;
        bundle = new CustomBundleManager("dialect.dialect", dialect.getName());
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbc);
    }

    public <T> SimpleRepository<T> getSimpleRepository(Class<T> type) {
        return new SimpleRepository<T>(this::getConnection, bundle, type);
    }

    public <T> SingleRowRepositry<T> getSingleRowRepositry(Class<T> type) {
        return new SingleRowRepositry<T>(this::getConnection, bundle, type);
    }

    public <T> KeyValueRepositry<T> getKeyValueRepositry(Class<T> type) {
        return new KeyValueRepositry<T>(this::getConnection, bundle, type);
    }

    public int execute(String sql, Object... params) throws ObjectRelationMappingException {
        int rows = 0;

        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            rows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        }

        return rows;
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> entities = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    T instance = mapper.map(rs);
                    entities.add(instance);
                }
            }

        } catch (SQLException e) {
            throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        } catch (IllegalArgumentException e) {
            throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        }

        return entities;
    }
}
