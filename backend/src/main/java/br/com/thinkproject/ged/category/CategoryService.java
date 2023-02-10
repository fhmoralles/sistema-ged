package br.com.thinkproject.ged.category;

import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class CategoryService {

    @Inject
    CategoryRepository categoryRepository;

    Integer countLevel = 1;
    Integer numTres = 3;

    public Category findByIdOrThrow(long categoryId) {
        return categoryRepository.findByIdOptional(categoryId)
            .orElseThrow(() -> new BusinessException("Categoria não encontrado"));
    }

    public List<Category> filter(CategoryFilter filters) {
        return categoryRepository.filter(filters);
    }

    public List<Category> filterFirstLevel(CategoryFilter filters) {
        return categoryRepository.filterAndCategoryHierarchyIsNull(filters);
    }

    public Category create(CategoryParams params) {

        Category categoryHierarchy = null;
        if (params.getCategoryHierarchyId() != null) {
            categoryHierarchy = findByIdOrThrow(params.getCategoryHierarchyId());
            validateLevelMoreThanFour(categoryHierarchy);
        }

        Category category = new Category(
            params.getName(),
            params.getType(),
            categoryHierarchy
        );

        category = categoryRepository.persist(category);

        return category;
    }

    public Category persist(Category category) {
        return categoryRepository.persist(category);
    }

    public Category update(long categoryId, CategoryParams params) {

        Category category = findByIdOrThrow(categoryId);
        Category categoryHierarchy = null;
        if (params.getCategoryHierarchyId() != null) {
            categoryHierarchy = findByIdOrThrow(params.getCategoryHierarchyId());
            validateLevelMoreThanFour(categoryHierarchy);
        }

        category.update(
            params.getName(),
            categoryHierarchy
        );
        return categoryRepository.persist(category);
    }

    public void validateLevelMoreThanFour(Category categoryHierarchy) {
        countLevel = 1;
        countLevel(categoryHierarchy);

        System.out.println(countLevel);
        if (countLevel > numTres) {
            throw new BusinessException("Já chegou no limite dos níveis dessa herança!");
        }
    }

    public void countLevel(Category categoryHierarchy) {
        if (categoryHierarchy.getCategoryHierarchy() != null) {
            countLevel += 1;
            this.countLevel(categoryHierarchy.getCategoryHierarchy());
        }
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long categoryId) {
        Category category = findByIdOrThrow(categoryId);

        if (!category.getDocuments().isEmpty()) {
            throw new BusinessException("Existe documento com essa categoria!");
        }

        for (Category categoryChild : category.getCategoriesChilds()) {
            delete(categoryChild.getId());
        }

        categoryRepository.delete(category);
    }
}
