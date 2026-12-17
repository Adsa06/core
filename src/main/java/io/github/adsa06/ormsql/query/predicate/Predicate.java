package io.github.adsa06.ormsql.query.predicate;

import java.util.List;

import io.github.adsa06.cbm.CustomBundleManager;

/**
 *  Predicate p = Predicate.eq("valor", 5);
 * 
 *  Con static import
 *  Predicate p2 = and(
 *      eq("valor", 5),
 *      or(
 *          eq("color", "rojo"),
 *          eq("color", "azul")
 *      )
 *  );
 */
public abstract class Predicate {
    
    // devuelve algo como "edad > ?"
    public abstract String toSql(CustomBundleManager bundle);

    // devuelve [18]
    public abstract List<Object> getParams();

    // LogicalOperator
    static Predicate and(Predicate... predicados) {
        return new CompositePredicate(LogicalOperator.AND, predicados);
    }

    static Predicate or(Predicate... predicados) {
        return new CompositePredicate(LogicalOperator.OR, predicados);
    }

    // Operator
    static Predicate eq(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.EQ, valor);
    }

    static Predicate gt(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.GT, valor);
    }

    static Predicate gteq(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.GTEQ, valor);
    }

    static Predicate lt(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.LT, valor);
    }

    static Predicate lteq(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.LTEQ, valor);
    }

    static Predicate noteq(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.NOTEQ, valor);
    }

    static Predicate like(String columna, Object valor) {
        return new SimplePredicate(columna, Operator.LIKE, valor);
    }

}