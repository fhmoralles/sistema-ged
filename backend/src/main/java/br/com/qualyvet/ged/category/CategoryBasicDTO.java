package br.com.qualyvet.ged.category;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryBasicDTO {

    public Long id;
    private String name;
    private String type;
    private Long categoryHierarchyId;
    //private List<CategoryBasicDTO> children;
    //private List<DocumentBasicDTO> documents;

    private String directoryHierarchy = "";

    public CategoryBasicDTO(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.type = category.getType().toString();

        if (category.getCategoryHierarchy() != null) {
            this.categoryHierarchyId = category.getCategoryHierarchy().getId();
        }
        /*
        if (!category.getCategoriesChilds().isEmpty()) {
            category.getCategoriesChilds().sort(Category::compareTo);
            this.children = ofEntities(category.getCategoriesChilds());
        }
        */
        this.buildDirectoryHierarchy(category);
    }

    public void buildDirectoryHierarchy(Category category) {
        directoryHierarchy = String.format("%s/" + directoryHierarchy, category.getName());
        if (category.getCategoryHierarchy() != null) {
            this.buildDirectoryHierarchy(category.getCategoryHierarchy());
        }
    }

    public static CategoryBasicDTO ofEntity(Category category) {
        return new CategoryBasicDTO(category);
    }

    public static List<CategoryBasicDTO> ofEntities(List<Category> categorys) {
        return categorys.stream().map(CategoryBasicDTO::new).collect(Collectors.toList());
    }

}
