package io.github.adsa06.ormsql.repository;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.adsa06.cbm.CustomBundleManager;
import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;
import io.github.adsa06.ormsql.mapping.annotation.Column;
import io.github.adsa06.ormsql.mapping.annotation.Table;
import io.github.adsa06.ormsql.query.predicate.Predicate;

public class SimpleRepository<T> implements Repository<T> {

    private Connection conn;
    private CustomBundleManager bundle;
    private Class<T> type;
    private EntityMetadata<T> meta;

    public SimpleRepository(Connection connection, CustomBundleManager bundle, Class<T> type) {
        this.conn = connection;
        this.bundle = bundle;
        this.type = type;
        meta = resolveMetadata();
    }

    @Override
    public List<T> find() throws ObjectRelationMappingException {
        List<T> entities = new ArrayList<>();

        String dataName = meta.columns().keySet().stream().collect(Collectors.joining(", "));
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(bundle.getString("select", dataName, meta.tableName()))) {

            while (rs.next()) {

                // Esto lo puedo modularizar para utilizarlo en los 2 find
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

    // La query no esta terminada, necesito el preparestatement, y poner
    // predicate.getParams()
    @Override
    public List<T> find(Predicate predicate) throws ObjectRelationMappingException {
        List<T> entities = new ArrayList<>();

        String dataName = meta.columns().keySet().stream().collect(Collectors.joining(", "));
        try (PreparedStatement stmt = conn.prepareStatement(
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

    @Override
    public List<T> save(List<T> entities) {
        if (entities == null || entities.isEmpty())
            return entities;

        // String dataName = meta.columns().keySet().stream().collect(Collectors.joining(", "));
        // try (Statement stmt = conn.createStatement();
        //         ResultSet rs = stmt.executeQuery(bundle.getString("select", dataName, meta.tableName()))) {

        //     while (rs.next()) {

        //         // Esto lo puedo modularizar para utilizarlo en los 2 find
        //         T instance = meta.constructor().newInstance();

        //         for (Map.Entry<String, ColumnMetadata<T>> entry : meta.columns().entrySet()) {
        //             entry.getValue().setter().accept(instance, rs.getObject(entry.getKey()));
        //         }

        //         entities.add(instance);
        //     }

        // } catch (SQLException e) {
        //     throw new ObjectRelationMappingException("Exception in the statment or resultset", e);
        // } catch (InstantiationException
        //         | IllegalAccessException
        //         | IllegalArgumentException
        //         | InvocationTargetException e) {
        //     throw new ObjectRelationMappingException("Cannot instantiate the object", e);
        // }

        return entities;
    }

    @Override
    public T save(T entity) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    @Override
    public int delete(Predicate predicate) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public boolean delete(List<T> entities) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public boolean delete(T entity) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public int update(Predicate predicate) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public List<T> update(List<T> entities) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public T update(T entity) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    // A ver eso lo tengo q cachear en un mapa, y utilizar Map.computeIfAbsent(key,
    // function)
    // Esta cacheada en la instancia del SimpleRepository
    @Override
    public EntityMetadata<T> resolveMetadata() throws ObjectRelationMappingException {

        if(type.getSuperclass() != null && type.getSuperclass() != Object.class)
            throw new ObjectRelationMappingException("Superclasses are not supported");

        if (!type.isAnnotationPresent(Table.class))
            throw new IllegalStateException("Class " + type.getName() + " is not annotated with @Table");

        String tableName = type.getAnnotation(Table.class).name();

        List<Field> fields = List.of(type.getDeclaredFields()).stream()
                .filter(f -> f.isAnnotationPresent(Column.class))
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .toList();

        Constructor<T> constructor;
        try {
            constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
        } catch (NoSuchMethodException | SecurityException e) {
            throw new ObjectRelationMappingException(
                    "An empty constructor of type " + type.getSimpleName() + " cannot be accessed", e);
        }

        Map<String, ColumnMetadata<T>> columns = new HashMap<>();

        for (Field f : fields) {
            String columnName = f.getAnnotation(Column.class).name();
            if (columnName.length() <= 0)
                columnName = f.getName();

            BiConsumer<T, Object> setter = (instance, value) -> {
                try {
                    f.setAccessible(true);
                    f.set(instance, value);
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    throw new ObjectRelationMappingException(
                            "The value of field " + f.getName() + " in " + type.getSimpleName() + " could not be set",
                            e);
                }
            };

            Function<T, Object> getter = (instance) -> {
                try {
                    f.setAccessible(true);
                    return f.get(instance);
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    throw new ObjectRelationMappingException("The value of field " + f.getName() + " in "
                            + type.getSimpleName() + " could not be retrieved", e);
                }
            };

            ColumnMetadata<T> column = new ColumnMetadata<>(setter, getter);
            columns.put(columnName, column);
        }

        return new EntityMetadata<T>(tableName, columns, constructor);
    }
}