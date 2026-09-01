package io.github.adsa06.ormsql.repository;

import java.sql.Connection;

import io.github.adsa06.cbm.CustomBundleManager;
import io.github.adsa06.ormsql.config.ThrowingSupplier;

public class SingleRowRepositry<T> implements Repository<T> {

    public SingleRowRepositry(ThrowingSupplier<Connection> connection, CustomBundleManager bundle, Class<T> type) {
        //TODO Auto-generated constructor stub
    }

    public T save(T entity) {
        throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    public T load() {
        throw new UnsupportedOperationException("Unimplemented method 'load'");
    }
}
