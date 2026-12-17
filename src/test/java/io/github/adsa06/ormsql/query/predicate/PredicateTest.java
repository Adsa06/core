package io.github.adsa06.ormsql.query.predicate;

import static io.github.adsa06.ormsql.query.predicate.Predicate.and;
import static io.github.adsa06.ormsql.query.predicate.Predicate.eq;
import static io.github.adsa06.ormsql.query.predicate.Predicate.gt;
import static io.github.adsa06.ormsql.query.predicate.Predicate.gteq;
import static io.github.adsa06.ormsql.query.predicate.Predicate.like;
import static io.github.adsa06.ormsql.query.predicate.Predicate.lt;
import static io.github.adsa06.ormsql.query.predicate.Predicate.lteq;
import static io.github.adsa06.ormsql.query.predicate.Predicate.noteq;
import static io.github.adsa06.ormsql.query.predicate.Predicate.or;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import io.github.adsa06.cbm.CustomBundleManager;

class PredicateTest {

    private final CustomBundleManager bundle = new CustomBundleManager("dialect.dialect", "h2");

    static Stream<Arguments> simplePredicates() {
        return Stream.of(
                arguments(eq("name", "Ada"), "name = ?", List.of("Ada")),
                arguments(gt("age", 18), "age > ?", List.of(18)),
                arguments(gteq("age", 18), "age >= ?", List.of(18)),
                arguments(lt("age", 65), "age < ?", List.of(65)),
                arguments(lteq("age", 65), "age <= ?", List.of(65)),
                arguments(noteq("status", "inactive"), "status <> ?", List.of("inactive")),
                arguments(like("name", "A%"), "name LIKE ?", List.of("A%")));
    }

    @ParameterizedTest
    @MethodSource("simplePredicates")
    void simplePredicateProducesSqlAndItsParameter(Predicate predicate, String expectedSql,
            List<Object> expectedParams) {
        assertEquals(expectedSql, predicate.toSql(bundle));
        assertEquals(expectedParams, predicate.getParams());
    }

    @Test
    void compositePredicateKeepsSqlAndParametersInPredicateOrder() {
        Predicate predicate = and(
                eq("name", "Ada"),
                gteq("age", 18),
                like("city", "A%"));

        assertEquals("(name = ? AND age >= ? AND city LIKE ?)", predicate.toSql(bundle));
        assertEquals(List.of("Ada", 18, "A%"), predicate.getParams());
    }

    @Test
    void nestedPredicatesKeepGroupingAndDepthFirstParameterOrder() {
        Predicate predicate = and(
                eq("active", true),
                or(eq("role", "admin"), eq("role", "editor")),
                lt("age", 65));

        assertEquals("(active = ? AND (role = ? OR role = ?) AND age < ?)", predicate.toSql(bundle));
        assertEquals(List.of(true, "admin", "editor", 65), predicate.getParams());
    }
}
