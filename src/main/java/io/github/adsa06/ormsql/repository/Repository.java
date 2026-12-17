package io.github.adsa06.ormsql.repository;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;
import io.github.adsa06.ormsql.mapping.annotation.Column;
import io.github.adsa06.ormsql.mapping.annotation.Id;
import io.github.adsa06.ormsql.mapping.annotation.Table;

public interface Repository<T> {

    record ColumnMetadata<T>(BiConsumer<T, Object> setter, Function<T, Object> getter) {}
    record EntityMetadata<T>(String tableName, Map<String, ColumnMetadata<T>> columns, Constructor<T> constructor, Optional<String> idName) {}

    // Como la metadata se guarda en el repository no puedo generar tablas con relaciones porque si no se ejecutaria varias veces
    default void buildDatabase(EntityMetadata<T> meta) {

    }

    default EntityMetadata<T> resolveMetadata(Class<T> type) throws ObjectRelationMappingException {

        if (type.getSuperclass() != null && type.getSuperclass() != Object.class)
            throw new ObjectRelationMappingException("Superclasses are not supported for the class " + type.getSimpleName());

        if (!type.isAnnotationPresent(Table.class))
            throw new IllegalStateException("Class " + type.getName() + " is not annotated with @Table");

        String tableName = type.getAnnotation(Table.class).name();

        List<Field> fields = Stream.of(type.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Column.class))
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .toList();

        List<Field> idFields = fields.stream().filter(f -> f.isAnnotationPresent(Id.class)).toList();
        Optional<String> idName = Optional.empty();
        if(idFields.size() > 1)
            throw new ObjectRelationMappingException("Multiple IDs are not supported for the class " + type.getSimpleName());
        else if(idFields.size() == 1) {
            Field idField = idFields.getFirst();
            String idFieldName = idField.getAnnotation(Column.class).name();
            if (idFieldName.isEmpty())
                idFieldName = idField.getName();

            idName = Optional.of(idFieldName);
        }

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

        return new EntityMetadata<T>(tableName, columns, constructor, idName);
    }
}