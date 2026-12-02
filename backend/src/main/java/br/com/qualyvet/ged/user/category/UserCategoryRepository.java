package br.com.qualyvet.ged.user.category;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserCategoryRepository extends CrudEntityRepository<UserCategory> {

    private static final QUserCategory USER_CATEGORY = QUserCategory.userCategory;

    UserCategoryRepository() {
        super(UserCategory.class, USER_CATEGORY);
    }

    public List<UserCategory> filterByUser(Long userId) {
        return listWhere(USER_CATEGORY.user.id.eq(userId));
    }

    public UserCategory filterByUserAndCategory(long userId, long categoryId) {
        return findOneWhere(USER_CATEGORY.user.id.eq(userId), USER_CATEGORY.category.id.eq(categoryId));
    }

    public List<UserCategory> filterByCategory(Long categoryId) {
        return listWhere(USER_CATEGORY.category.id.eq(categoryId));
    }
}
