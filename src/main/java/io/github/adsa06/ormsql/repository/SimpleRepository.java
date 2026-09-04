package io.github.adsa06.ormsql.repository;

import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.github.adsa06.cbm.CustomBundleManager;
import io.github.adsa06.ormsql.config.ThrowingSupplier;
import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;
import io.github.adsa06.ormsql.query.predicate.Predicate;

public class SimpleRepository<T> implements Repository<T> {

    private final ThrowingSupplier<Connection> connection;
    private final CustomBundleManager bundle;
    private final EntityMetadata<T> meta;

    public SimpleRepository(ThrowingSupplier<Connection> connection, CustomBundleManager bundle, Class<T> type) {
        this.connection = connection;
        this.bundle = bundle;
        meta = resolveMetadata(type);
    }

    public List<T> find() throws ObjectRelationMappingException {
        List<T> entities = new ArrayList<>();

        String dataName = String.join(", ", meta.columns().keySet());
        try (Connection conn = connection.get();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(bundle.getString("select", dataName, meta.tableName()))) {

            while (rs.next()) {

                // Esto lo puedo modularizar para utilizarlo en los 2 find (No lo hare hasta si
                // solo se utiliza en esos 2 sitios)
                T instance = meta.constructor().newInstance();

                for (Map.Entry<String, ColumnMetadata<T>> entry : meta.columns().entrySet()) {
                    entry.getValue().setter().accept(instance, rs.getObject(entry.getKey()));
                }

                entities.add(instance);
            }

        } catch (SQLException e) {
            throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        } catch (InstantiationException
                 | IllegalAccessException
                 | IllegalArgumentException
                 | InvocationTargetException e) {
            throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        }

        return entities;
    }

    public List<T> find(Predicate predicate) throws ObjectRelationMappingException {
        List<T> entities = new ArrayList<>();

        String dataName = String.join(", ", meta.columns().keySet());
        try (Connection conn = connection.get();
             PreparedStatement stmt = conn.prepareStatement(
                     bundle.getString("selectWhere", dataName,
                             meta.tableName(), predicate.toSql(bundle)))) {

            List<Object> objects = predicate.getParams();
            for (int i = 0; i < objects.size(); i++) {
                stmt.setObject(i + 1, objects.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    T instance = meta.constructor().newInstance();

                    for (Map.Entry<String, ColumnMetadata<T>> entry : meta.columns().entrySet()) {
                        entry.getValue().setter().accept(instance, rs.getObject(entry.getKey()));
                    }
                    entities.add(instance);
                }
            }

        } catch (SQLException e) {
            throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        } catch (InstantiationException
                 | IllegalAccessException
                 | IllegalArgumentException
                 | InvocationTargetException e) {
            throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        }

        return entities;
    }

    public List<T> save(List<T> entities) {
        // insert=INSERT INTO {0} ({1}) VALUES {2};
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    public T save(T entity) {
        throw new UnsupportedOperationException("Unimplemented method 'save'");

        // String dataName =
        // meta.columns().keySet().stream().collect(Collectors.joining(", "));
        // String insertValues = String.join(", ",
        // Collections.nCopies(meta.columns().size(), "?"));

        // try (Connection conn = connection.get();
        // PreparedStatement stmt = conn.prepareStatement(
        // bundle.getString("selectWhere", meta.tableName(),
        // dataName, insertValues))) {

        // for (int i = 0; i < meta.columns().size(); i++) {
        // stmt.setObject(i + 1, objects.get(i));
        // }

        // } catch (SQLException e) {
        // throw new ObjectRelationMappingException("Exception in the statment or
        // resultset", e);
        // } catch (InstantiationException
        // | IllegalAccessException
        // | IllegalArgumentException
        // | InvocationTargetException e) {
        // throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        // }
    }

    public int delete(Predicate predicate) {
        // delete=DELETE FROM {0} WHERE {1};

        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    public boolean delete(List<T> entities) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    public boolean delete(T entity) {
        // delete=DELETE FROM {0} WHERE {1} = ?;
        String idName = meta.idName().orElseThrow(() -> new ObjectRelationMappingException("To delete an object, you must have a field with the “Column” and “Id” annotations."));
        Object args = meta.columns().get(idName).getter().apply(entity);
        try (Connection conn = connection.get();
             PreparedStatement stmt = conn.prepareStatement(
                     bundle.getString("delete", meta.tableName(), idName))) {

            stmt.setObject(1, args);

        } catch (SQLException e) {
            throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        } catch (IllegalArgumentException e) {
            throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        }

        return false;
    }

    public int update(Predicate predicate) {
        // update=UPDATE {0} SET {1} WHERE {2};

        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    public List<T> update(List<T> entities) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    public T update(T entity) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }
}