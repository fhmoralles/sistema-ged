package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.auth.TokenIssuer;
import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import br.com.qualyvet.ged.user.UserType;
import com.cronutils.utils.StringUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@Transactional
public class CategoryService {

    @Inject
    CategoryRepository categoryRepository;

    Integer countLevel = 1;
    Integer num3 = 3;

    @Inject
    UserService userService;

    @Inject
    @CurrentUser
    User user;

    @ConfigProperty(name = "painel.url")
    String painelUrl;
    
    @Inject
    TokenIssuer tokenIssuer;
    
    public Category findByIdOrThrow(long categoryId) {
        return categoryRepository.findByIdOptional(categoryId)
            .orElseThrow(() -> new BusinessException("Categoria não encontrado"));
    }

    public List<Category> filter(CategoryFilter filters) {
        return categoryRepository.filter(filters);
    }

    public List<Category> filterFirstLevel(CategoryFilter filters) {
        if (user.getType().equals(UserType.TECHNICAL) || user.getType().equals(UserType.FISCAL)) {
            filters.setType(CategoryType.COLLECTION);
        }

        return categoryRepository.filterAndCategoryHierarchyIsNull(filters);
    }

    public List<Category> filterLibraryFirstLevel(String token) {

        return categoryRepository.filterAndCategoryHierarchyIsNull(new CategoryFilter(CategoryType.LIBRARY))
            .stream()
            .filter(categoryFilter -> 
                checkCategoryHasToken(categoryFilter, token)
                || checkDocumentHasToken(categoryFilter, token))
            .collect(Collectors.toList());
        
    }

    public List<Category> filterLibraryChildren(Long categoryId, String token) {

        // .filter(c -> checkHasDocument(c))
        Category category = findByIdOrThrow(categoryId);
        return category.getCategoriesChilds()
            .stream()
            .filter(categoryFilter -> 
                checkCategoryHasToken(categoryFilter, token)
                || checkDocumentHasToken(categoryFilter, token))
            .collect(Collectors.toList());
    }

    public Boolean checkHasDocument(Category category) {
        if (!category.getDocuments().isEmpty()) {
            return true;
        } else {
            for (Category categoryChild : category.getCategoriesChilds()) {
                if (checkHasDocument(categoryChild)) {
                    return true;
                }
            }
        }

        return false;
    }

    public List<Category> filterCollectionFirstLevel(Long clienteId) {
        User user = userService.findByIdOrThrow(this.user.getId());
        List<Long> clientIds;

        if (clienteId != null && clienteId > 0) {
            clientIds = new ArrayList<>();
            clientIds.add(clienteId);
        } else if (!user.getType().equals(UserType.ADMIN)) {
            clientIds = user.getClients().stream().map(c -> c.getClient().getId())
                .collect(Collectors.toList());
        } else {
            clientIds = null;
        }

        return categoryRepository.filterAndCategoryHierarchyIsNull(new CategoryFilter(CategoryType.COLLECTION))
            .stream()
            .filter(categoryFilter -> 
                   checkHasDocumentWithClient(categoryFilter, clientIds) 
                && checkUserCategoryIsPermited(categoryFilter))
            .collect(Collectors.toList());
    }

    public List<Category> filterCollectionChildren(Long categoryId, Long clienteId) {

        Category category = findByIdOrThrow(categoryId);
        User user = userService.findByIdOrThrow(this.user.getId());
        List<Long> clientIds;

        if (clienteId != null && clienteId > 0) {
            clientIds = new ArrayList<>();
            clientIds.add(clienteId);
        } else if (!user.getType().equals(UserType.ADMIN)) {
            clientIds = user.getClients().stream().map(c -> c.getClient().getId())
                .collect(Collectors.toList());
        } else {
            clientIds = null;
        }

        return category.getCategoriesChilds()
            .stream()
            .filter(categoryFilter -> 
                   checkHasDocumentWithClient(categoryFilter, clientIds)
                && checkUserCategoryIsPermited(categoryFilter))
            .collect(Collectors.toList());
    }

    private Boolean checkHasDocumentWithClient(Category category, List<Long> clientIds) {

        System.out.println("checkHasDocumentWithClient -> 1 -> " + category.getId() + " - " + category.getName());
        System.out.println("checkHasDocumentWithClient -> 1 -> " + clientIds + " - " + 
                (category.getCategoryHierarchy() != null ? category.getCategoryHierarchy().getId() : "raiz"));
        List<Document> documentsClientList = category.getDocuments()
            .stream()
            .filter(d -> clientIds != null
                ? d.getClient() != null && d.getClient().getActive()
                ? clientIds.contains(d.getClient().getId()) : false
                : d.getClient() == null || (d.getClient() != null && d.getClient().getActive()))
            .collect(Collectors.toList());

        System.out.println("checkHasDocumentWithClient -> 2");
        if (!documentsClientList.isEmpty()) {
            System.out.println("checkHasDocumentWithClient -> 3");
            return true;
        } else {
            System.out.println("checkHasDocumentWithClient -> 4");
            for (Category categoryChild : category.getCategoriesChilds()) {
                if (checkHasDocumentWithClient(categoryChild, clientIds)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean checkUserCategoryIsPermited(Category categoryFilter) {
        if (!user.getType().equals(UserType.FISCAL)) {
            return true;
        }

        // O usuario do tipo FISCAL tem acesso a categoria.
        if (!categoryFilter.getCategoriesChilds().isEmpty()) {
            for (Category categoryChildren: categoryFilter.getCategoriesChilds()) {
                boolean categoryPermited = this.checkUserCategoryIsPermited(categoryChildren);
                if (categoryPermited) {
                    return true;
                }
            }

            return false;
        } else {
            return user.getCategories()
                .stream()
                .anyMatch(userCategory -> userCategory.getCategory().getId()
                    .equals(categoryFilter.getId()));
        }
    }
    
    private Boolean checkCategoryHasToken(Category category, String token) {

        if (token != null && !token.equals(StringUtils.EMPTY)) {
            if (category.getCategoriesChilds().size() > 0) {
                for (Category categoryChildren: category.getCategoriesChilds()) {
                    if (this.checkCategoryHasToken(categoryChildren, token)) {
                        return true;
                    }
                }

                return category.getName().toLowerCase().contains(token.toLowerCase());
            } else {
                return category.getName().toLowerCase().contains(token.toLowerCase());
            }
        }

        return true;
    }

    private Boolean checkDocumentHasToken(Category category, String token) {
        
        if (token != null && !token.equals(StringUtils.EMPTY)) {
            if (category.getCategoriesChilds().size() > 0) {
                for (Category categoryChildren: category.getCategoriesChilds()) {
                    if (this.checkDocumentHasToken(categoryChildren, token)) {
                        return true;
                    }
                }
            } else if (category.getDocuments().size() > 0) {
                return category.getDocuments()
                    .stream()
                    .anyMatch(document -> 
                        document.getName().contains(token) 
                        || document.getFiles().stream()
                            .anyMatch(file -> file.getFile().getName().contains(token))
                    );
            }
        }

        return false;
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
            categoryHierarchy,
            params.getOrder()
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
            categoryHierarchy,
            params.getOrder()
        );
        return categoryRepository.persist(category);
    }

    public void validateLevelMoreThanFour(Category categoryHierarchy) {
        countLevel = 1;
        countLevel(categoryHierarchy);

        if (countLevel > num3) {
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

    public CategoryLinkDTO linkGenerate(Long documentId, Long userId) {
        User userLink = userService.findByIdOrThrow(userId);
        String token = tokenIssuer.issueForLogin(userLink, true);
        String link = String.format("%s/collection?token=%s&documentId=%s",
            painelUrl, token, documentId);

        return new CategoryLinkDTO(link);
    }

}
