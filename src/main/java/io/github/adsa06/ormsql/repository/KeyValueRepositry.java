package io.github.adsa06.ormsql.repository;

import java.sql.Connection;

import io.github.adsa06.cbm.CustomBundleManager;
import io.github.adsa06.ormsql.config.ThrowingSupplier;
import io.github.adsa06.ormsql.exception.ObjectRelationMappingException;

public class KeyValueRepositry<T> implements Repository<T> {

    public KeyValueRepositry(ThrowingSupplier<Connection> connection, CustomBundleManager bundle, Class<T> type) {
        //TODO Auto-generated constructor stub
    }

    public T find() throws ObjectRelationMappingException {
        throw new UnsupportedOperationException("Unimplemented method 'find'");
    }

    public T save(T entity) {
        throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    public boolean delete() {
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    public T update(T entity) {
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }
}
