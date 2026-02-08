package br.com.qualyvet.ged.user.category;

import br.com.qualyvet.ged.category.Category;
import br.com.qualyvet.ged.category.CategoryService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserCategoryService {

    @Inject
    UserCategoryRepository userCategoryRepository;

    @Inject
    CategoryService categoryService;

    @Inject
    UserService userService;

    public UserCategory findByIdOrThrow(long userCategoryId) {
        return userCategoryRepository.findByIdOptional(userCategoryId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<UserCategory> filterByUser(Long userId) {
        return userCategoryRepository.filterByUser(userId);
    }

    public UserCategory filterByUserAndCategory(Long userId, Long categoryId) {
        return userCategoryRepository.filterByUserAndCategory(userId, categoryId);
    }

    public UserCategory create(Long userId, Long categoryId) {
        UserCategory userCategory = filterByUserAndCategory(userId, categoryId);
        Category category = categoryService.findByIdOrThrow(categoryId);
        User user = userService.findByIdOrThrow(userId);

        if (userCategory == null) {
            userCategory = new UserCategory(user, category);
        }

        return userCategoryRepository.persist(userCategory);
    }

    public void delete(long userCategoryId) {
        var userCategory = findByIdOrThrow(userCategoryId);
        userCategoryRepository.delete(userCategory);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByUser(long userId) {
        List<UserCategory> userCategoryList = this.filterByUser(userId);
        for (UserCategory userCategory : userCategoryList) {
            userCategoryRepository.delete(userCategory);
        }
    }

    public void deleteByCategory(long categoryId) {
        List<UserCategory> userCategoryList = this.filterByCategory(categoryId);
        for (UserCategory userCategory : userCategoryList) {
            userCategoryRepository.delete(userCategory);
        }
    }

    public List<UserCategoryParams> getParamsByUser(long userId) {
        return this.filterByUser(userId).stream()
                .map(userCategory -> new UserCategoryParams(userCategory.getCategory()))
                .collect(Collectors.toList());
    }

    public List<UserCategory> filterByCategory(Long categoryId) {
        return userCategoryRepository.filterByCategory(categoryId);
    }
}
