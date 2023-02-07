package br.com.thinkproject.ged.category;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class CategoryRepository extends CrudEntityRepository<Category> {

    private static final QCategory CATEGORY = QCategory.category;

    CategoryRepository() {
        super(Category.class, CATEGORY);
    }

    public List<Category> filterAndCategoryHierarchyIsNull(CategoryFilter filters) {
        return searchQuery(filters.getSearch(), CATEGORY.name)
            .where(CATEGORY.categoryHierarchy.isNull())
            .where(Queries.optional(CATEGORY.type::eq, filters.getType()))
            .orderBy(CATEGORY.name.asc())
            .fetch();
    }

    public List<Category> filter(CategoryFilter filters) {
        return searchQuery(filters.getSearch(), CATEGORY.name)
            .where(Queries.optional(CATEGORY.type::eq, filters.getType()))
            .orderBy(CATEGORY.name.asc())
            .fetch();
    }

}
