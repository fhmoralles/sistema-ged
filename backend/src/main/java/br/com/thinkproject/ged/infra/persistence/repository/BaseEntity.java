package br.com.thinkproject.ged.infra.persistence.repository;

import java.util.Objects;

/**
 * The interface that every JPA entity must implement to use the {@link CrudEntityRepository}.
 *
 * @param <T> the concrete entity type
 */
public interface BaseEntity<T> {

    Long getId();

    default boolean equalsById(BaseEntity<T> other) {
        return Objects.equals(getId(), other.getId());
    }

    default boolean notEqualsById(BaseEntity<T> other) {
        return !Objects.equals(getId(), other.getId());
    }

}
