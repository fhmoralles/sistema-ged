package br.com.thinkproject.ged.infra.persistence.repository;

import br.com.thinkproject.ged.auth.CurrentUser;
import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.user.Role;
import br.com.thinkproject.ged.user.Usuario;
import com.querydsl.core.types.EntityPath;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.jpa.impl.JPAQuery;
import javax.inject.Inject;
import javax.persistence.EntityManager;

public abstract class CrudEntityRepository<T extends BaseEntity<T>> extends AbstractBaseRepository
    implements ReadEntityRepository<T> {

    @Inject
    @CurrentUser
    Usuario user;

    private final Class<T> type;
    private final EntityPath<T> entityPath;

    protected CrudEntityRepository(Class<T> type, EntityPath<T> entityPath) {
        this.type = type;
        this.entityPath = entityPath;
    }

    public T persist(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    public T merge(T entity) {
        entityManager.merge(entity);
        return entity;
    }

    public void delete(T entity) {
        entityManager.remove(entity);
    }

    @Override
    public Class<T> entityClass() {
        return type;
    }

    @Override
    public EntityPath<T> entityPath() {
        return entityPath;
    }

    @Override
    public EntityManager entityManager() {
        return entityManager;
    }

    public Role getRoleUser() {
        return user.getRole();
    }

    public JPAQuery<T> searchQuery(String search, StringPath... paths) {
        return entityQuery().where(Queries.search(search, paths));
    }

    public JPAQuery<T> entityQuery() {
        return query().selectFrom(entityPath());
    }

}
