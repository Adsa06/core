package io.github.adsa06.ormsql.query.predicate;

public enum Operator {
    EQ("equal"),
    GT("greaterThan"),
    GTEQ("greaterThanOrEqualTo"),
    LT("lessThan"),
    LTEQ("lessThanOrEqualTo"),
    NOTEQ("notEqualTo"),
    LIKE("like");

    private final String statmentId;

    Operator(String statementId) {
        this.statmentId = statementId;
    }

    public String getStatementId() {
        return statmentId;
    }
}
