package br.com.thinkproject.ged.infra.persistence.repository;

import com.querydsl.jpa.impl.JPAQueryFactory;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

public abstract class AbstractBaseRepository {

    @PersistenceContext
    protected EntityManager entityManager;

    public JPAQueryFactory query() {
        return new JPAQueryFactory(entityManager);
    }

}
