package io.github.adsa06.ormsql.repository;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;
import io.github.adsa06.ormsql.query.predicate.Predicate;

public interface Repository<T> {
    List<T> find() throws ObjectRelationMappingException;
    List<T> find(Predicate predicate) throws ObjectRelationMappingException;

    List<T> save(List<T> entities);
    T save(T entity);

    int delete(Predicate predicate);
    boolean delete(List<T> entities);
    boolean delete(T entity);

    int update(Predicate predicate);
    List<T> update(List<T> entities);
    T update(T entity);


    record ColumnMetadata<T>(BiConsumer<T, Object> setter, Function<T, Object> getter) {}
    record EntityMetadata<T>(String tableName, Map<String, ColumnMetadata<T>> columns, Constructor<T> constructor) {}

    EntityMetadata<T> resolveMetadata() throws ObjectRelationMappingException;
}
