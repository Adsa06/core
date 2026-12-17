package io.github.adsa06.ormsql.query.predicate;

import java.util.List;
import java.util.stream.Collectors;

import io.github.adsa06.cbm.CustomBundleManager;

public class CompositePredicate extends Predicate {
    private final List<Predicate> predicates;
    private final LogicalOperator op; // AND, OR
    // toSql() -> "(" + join con " AND "/" OR " + ")"

    protected CompositePredicate(LogicalOperator op, Predicate... predicados) {
        this.predicates = List.of(predicados);
        this.op = op;
    }

    @Override
    public String toSql(CustomBundleManager bundle) {
        return "(" + predicates.stream().map(p -> p.toSql(bundle))
                .collect(Collectors.joining(" " + bundle.getString(op.getStatementId()) + " ")) + ")";
    }

    @Override
    public List<Object> getParams() {
        return predicates.stream()
                .flatMap(p -> p.getParams().stream())
                .collect(Collectors.toList());
    }
}