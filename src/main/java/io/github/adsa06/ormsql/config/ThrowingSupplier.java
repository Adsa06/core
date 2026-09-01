package io.github.adsa06.ormsql.config;

import java.sql.SQLException;

@FunctionalInterface
public interface ThrowingSupplier<T> {
    T get() throws SQLException;
}

