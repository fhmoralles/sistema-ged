package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.document.DocumentBasicDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryHierarchyFullDTO {

    public Long id;
    private String name;
    private String type;
    private Long categoryHierarchyId;
    private List<CategoryHierarchyFullDTO> children;
    private List<DocumentBasicDTO> documents;

    private String directoryHierarchy = "";

    public CategoryHierarchyFullDTO(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.type = category.getType().toString();

        if (category.getCategoryHierarchy() != null) {
            this.categoryHierarchyId = category.getCategoryHierarchy().getId();
        }

        if (!category.getCategoriesChilds().isEmpty()) {
            category.getCategoriesChilds().sort(Category::compareTo);
            this.children = ofEntities(category.getCategoriesChilds());
        }

        if (!category.getDocuments().isEmpty()) {
            this.documents = DocumentBasicDTO
                    .ofEntities(category.getDocuments());
        }

        this.buildDirectoryHierarchy(category);
    }

    public void buildDirectoryHierarchy(Category category) {
        directoryHierarchy = String.format("%s/" + directoryHierarchy, category.getName());
        if (category.getCategoryHierarchy() != null) {
            this.buildDirectoryHierarchy(category.getCategoryHierarchy());
        }
    }

    public static CategoryHierarchyFullDTO ofEntity(Category category) {
        return new CategoryHierarchyFullDTO(category);
    }

    public static List<CategoryHierarchyFullDTO> ofEntities(List<Category> categorys) {
        return categorys.stream().map(CategoryHierarchyFullDTO::new).collect(Collectors.toList());
    }

}
