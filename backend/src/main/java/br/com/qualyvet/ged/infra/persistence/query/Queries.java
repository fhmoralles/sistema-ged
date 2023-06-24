package br.com.qualyvet.ged.infra.persistence.query;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.core.types.dsl.TemporalExpression;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.Arrays;
import java.util.Collection;
import java.util.function.Function;

/**
 * Helper functions for build and compose QueryDSL queries.
 */
public class Queries {

    public static final BooleanExpression EMPTY_EXPRESSION = null;

    private Queries() {
    }

    public static <T> BooleanExpression optional(Function<T, BooleanExpression> expressionFunction, T value) {
        return value == null ? EMPTY_EXPRESSION : expressionFunction.apply(value);
    }

    public static BooleanExpression emptyOptional(
        Function<String, BooleanExpression> expressionFunction,
        String value
    ) {
        return value == null || value.isEmpty() ? null : expressionFunction.apply(value);
    }

    public static <T> BooleanExpression emptyOptional(
        Function<Collection<T>, BooleanExpression> expressionFunction,
        Collection<T> value
    ) {
        return value == null || value.isEmpty() ? EMPTY_EXPRESSION : expressionFunction.apply(value);
    }

    public static <T extends Comparable<?>> BooleanExpression optionalBetween(
        TemporalExpression<T> temporalExpression,
        T from,
        T to
    ) {
        if (from == null && to == null) {
            return EMPTY_EXPRESSION;
        }

        return temporalExpression.between(from, to);
    }

    /**
     * Creates a Predicate that checks if searchTerm is in one of the provided paths (case insensitive).
     * In SQL this will be something like:
     * <br>
     * <code>
     * path1 like '%' + searchTerm + '%' or path2 like '%' + searchTerm + '%'
     * </code>
     *
     * @param searchTerm the search term
     * @param paths      the paths to search in
     * @return A Predicate that searches for searchTerm in the provided paths
     */
    public static Predicate search(String searchTerm, StringPath... paths) {
        if (searchTerm == null || searchTerm.isEmpty()) {
            return EMPTY_EXPRESSION;
        }
        
        //StringExpression expr = Expressions.stringTemplate("FUNCTION('unaccent', {0})", searchTerm);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        
        return Arrays.stream(paths)
            .reduce(
                booleanBuilder,
                (builder, path) -> 
                    builder.or(
                        Expressions.stringTemplate("FUNCTION('public.unaccent', {0})", path).likeIgnoreCase(
                        Expressions.stringTemplate("FUNCTION('public.unaccent', {0})", '%' + searchTerm + '%'))
                    )
                   .or(path.containsIgnoreCase(searchTerm)),
                BooleanBuilder::or
            ).getValue();

//        return Arrays.stream(paths)
//            .reduce(
//                booleanBuilder,
//                (builder, path) ->
//                    builder.or(
//                        Expressions.stringTemplate("FUNCTION('avalonead.unaccent', {0})", path).likeIgnoreCase(
//                        Expressions.stringTemplate("FUNCTION('avalonead.unaccent', {0})", '%' + searchTerm + '%'))
//                    )
//                   .or(path.containsIgnoreCase(searchTerm)),
//                BooleanBuilder::or
//            ).getValue();

        /*
        return Arrays.stream(paths)
            .reduce(
                new BooleanBuilder(),
                (builder, path) -> builder.or(path.containsIgnoreCase(searchTerm)),
                (builder, path) -> builder.or(unaccent(path).containsIgnoreCase(unaccent(searchTerm))),
                BooleanBuilder::or
            ).getValue();
        */
    }

    /*
    private static StringExpression unaccent(StringPath path) {
        return Expressions.stringTemplate(UNACCENT_FUNCTION_TEMPLATE, path);
    }

    private static StringTemplate unaccent(String value) {
        return Expressions.stringTemplate(UNACCENT_FUNCTION_TEMPLATE, value);
    }
    */

    /**
     * Executes the query returning a boolean meaning whether or not there are results in the query.
     *
     * @param query the input query
     * @return true if the query has more than one result, or false otherwise
     */
    public static boolean exists(JPAQuery<?> query) {
        Integer result = query
            .select(Expressions.ONE)
            .limit(1)
            .fetchOne();

        return result != null;
    }

}
