package br.com.thinkproject.ged.infra.persistence.query;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import java.util.function.Function;

/**
 * A boolean builder that accepts null values, that is, when a value is null, the expression is ignored.
 */
public class OptionalBooleanBuilder {

    private BooleanBuilder builder;

    private OptionalBooleanBuilder(BooleanBuilder builder) {
        this.builder = builder;
    }

    public static OptionalBooleanBuilder empty() {
        return new OptionalBooleanBuilder(new BooleanBuilder());
    }

    public static OptionalBooleanBuilder of(Predicate initial) {
        return new OptionalBooleanBuilder(new BooleanBuilder(initial));
    }

    public <T> OptionalBooleanBuilder notNullAnd(Function<T, BooleanExpression> expressionFunction, T value) {
        if (value == null) {
            return this;
        }

        return new OptionalBooleanBuilder(builder.and(expressionFunction.apply(value)));
    }

    public OptionalBooleanBuilder notEmptyAnd(Function<String, BooleanExpression> expressionFunction, String value) {
        if (isEmpty(value)) {
            return this;
        }

        return new OptionalBooleanBuilder(builder.and(expressionFunction.apply(value)));
    }

    public <T> OptionalBooleanBuilder notNullOr(Function<T, BooleanExpression> expressionFunction, T value) {
        if (value == null) {
            return this;
        }

        return new OptionalBooleanBuilder(builder.or(expressionFunction.apply(value)));
    }

    public OptionalBooleanBuilder notEmptyOr(Function<String, BooleanExpression> expressionFunction, String value) {
        if (isEmpty(value)) {
            return this;
        }

        return new OptionalBooleanBuilder(builder.or(expressionFunction.apply(value)));
    }

    public OptionalBooleanBuilder and(OptionalBooleanBuilder other) {
        return new OptionalBooleanBuilder(this.builder.and(other.builder));
    }

    public OptionalBooleanBuilder or(OptionalBooleanBuilder other) {
        return new OptionalBooleanBuilder(this.builder.or(other.builder));
    }

    public Predicate getValue() {
        return builder.getValue();
    }

    private boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

}
