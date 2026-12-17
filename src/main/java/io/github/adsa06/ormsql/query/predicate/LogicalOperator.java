package io.github.adsa06.ormsql.query.predicate;

public enum LogicalOperator {
    AND("and"),
    OR("or");

    private final String statementId;

    LogicalOperator(String statementId) {
        this.statementId = statementId;
    }

    public String getStatementId() {
        return statementId;
    }
}
