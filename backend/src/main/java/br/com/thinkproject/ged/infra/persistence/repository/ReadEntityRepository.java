package br.com.thinkproject.ged.infra.persistence.repository;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import com.querydsl.core.types.EntityPath;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.CollectionPath;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.SetPath;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.persistence.AttributeNode;
import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import javax.persistence.Subgraph;

@SuppressWarnings("checkstyle:MethodCount")
public interface ReadEntityRepository<T extends BaseEntity<T>> {

    Class<T> entityClass();

    EntityPath<T> entityPath();

    EntityManager entityManager();

    JPAQueryFactory query();

    private NumberPath<Long> entityIdPath() {
        PathBuilder<T> entity = new PathBuilder<>(entityClass(), entityPath().getMetadata());
        return entity.getNumber("id", Long.class);
    }

    default JPAQuery<T> entityQuery() {
        return query().selectFrom(entityPath());
    }

    /**
     * Finds an entity that have the given ID as primary key.
     *
     * @param id the ID of the entity to look for
     * @return the entity that have the given ID or <code>null</code> if not found
     */
    default T findById(long id) {
        return entityManager().find(entityClass(), id);
    }

    /**
     * Finds an entity that have the given ID as primary key and fetch the specified associations.
     *
     * @param id                  the ID of the entity to look for
     * @param associationsToFetch the path to the entity's associations to fetch
     * @return the entity that have the given ID or <code>null</code> if not found
     */
    default T findByIdWithAssociations(long id, Path<?>... associationsToFetch) {
        Map<String, Object> hints = generateHintsWithAssociationGraph(associationsToFetch);

        return entityManager().find(entityClass(), id, hints);
    }

    /**
     * Finds an entity that have the given ID as primary key.
     *
     * @param id the ID of the entity to look for
     * @return an {@link Optional} containing the found entity as value or <code>Optional.empty()</code> if not found
     */
    default Optional<T> findByIdOptional(long id) {
        return Optional.ofNullable(findById(id));
    }

    /**
     * Finds an entity that have the given ID as primary key and fetch the specified associations.
     *
     * @param id                  the ID of the entity to look for
     * @param associationsToFetch the path to the entity's associations to fetch
     * @return an {@link Optional} containing the found entity as value or <code>Optional.empty()</code> if not found
     */
    default Optional<T> findByIdOptionalWithAssociations(long id, Path<?>... associationsToFetch) {
        return Optional.ofNullable(findByIdWithAssociations(id, associationsToFetch));
    }

    default T findOneWhere(Predicate predicate) {
        return entityQuery().where(predicate).fetchOne();
    }

    default T findOneWhere(Predicate... predicates) {
        return entityQuery().where(predicates).fetchOne();
    }

    default Optional<T> findOneOptionalWhere(Predicate predicate) {
        return Optional.ofNullable(findOneWhere(predicate));
    }

    default T findFirstWhere(Predicate predicate) {
        return entityQuery().where(predicate).fetchFirst();
    }

    default T findFirstWhere(Predicate... predicates) {
        return entityQuery().where(predicates).fetchFirst();
    }

    default List<T> listWhere(Predicate predicate) {
        return entityQuery().where(predicate).fetch();
    }

    default List<T> listWhere(Predicate... predicates) {
        return entityQuery().where(predicates).fetch();
    }

    default boolean existsWhere(Predicate predicate) {
        return Queries.exists(entityQuery().where(predicate));
    }

    default boolean existsWhere(Predicate... predicates) {
        return Queries.exists(entityQuery().where(predicates));
    }

    default boolean existsById(long id) {
        return existsWhere(entityIdPath().eq(id));
    }

    default long countWhere(Predicate predicate) {
        return entityQuery().where(predicate).fetchCount();
    }

    default long countWhere(Predicate... predicates) {
        return entityQuery().where(predicates).fetchCount();
    }

    //default JPAQuery<T> searchQuery(String search, StringPath... paths) {
    //    return entityQuery().where(Queries.search(search, paths));
    //}

    //default List<T> search(String search, StringPath... paths) {
    //    return searchQuery(search, paths).fetch();
    //}

    default JPAQuery<T> fetchAssociations(JPAQuery<T> query, Path<?>... associationsToFetch) {

        for (Path<?> path : associationsToFetch) {
            if (path instanceof EntityPath) {
                query.join((EntityPath<?>) path).fetchJoin();
            } else if (path instanceof SetPath) {
                query.join((SetPath<?, ?>) path).fetchJoin();
            } else if (path instanceof CollectionPath) {
                query.join((CollectionPath<?, ?>) path).fetchJoin();
            } else {
                throw new IllegalArgumentException("Path '" + path + "' is not an association");
            }
        }

        return query;
    }

    private Map<String, Object> generateHintsWithAssociationGraph(Path<?>[] associationsToFetch) {
        EntityGraph<T> graph = entityManager().createEntityGraph(entityClass());

        for (Path<?> association : associationsToFetch) {
            // With a path like QBook.book.authors, the association.toString() returns "book.authors"
            String[] strPaths = association.toString().split("\\.");

            var first = strPaths[1];

            Subgraph<?> subgraph = findSubGraph(graph.getAttributeNodes(),
                first).orElseGet(() -> graph.addSubgraph(first));

            for (int i = 2; i < strPaths.length; i++) {
                String attribute = strPaths[i];

                Subgraph<?> finalSubgraph = subgraph;
                subgraph = findSubGraph(finalSubgraph.getAttributeNodes(), attribute)
                    .orElseGet(() -> finalSubgraph.addSubgraph(attribute));
            }
        }

        return Map.of("javax.persistence.loadgraph", graph);
    }

    private Optional<Subgraph<?>> findSubGraph(List<AttributeNode<?>> attributeNodes, String attributeName) {
        return attributeNodes.stream().filter(node -> node.getAttributeName()
            .equals(attributeName)).findFirst().map(node -> (Subgraph<?>) node.getSubgraphs()
            .values().iterator().next());
    }

}
