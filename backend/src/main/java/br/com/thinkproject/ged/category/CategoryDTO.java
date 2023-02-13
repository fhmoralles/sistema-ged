package br.com.thinkproject.ged.category;

import br.com.thinkproject.ged.document.DocumentBasicDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryDTO {

    public Long id;
    private String name;
    private String type;
    private Long categoryHierarchyId;
    private List<CategoryDTO> children;
    private List<DocumentBasicDTO> documents;

    private String directoryHierarchy = "";

    public CategoryDTO(Category category) {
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
            this.documents = DocumentBasicDTO.
                ofEntities(category.getDocuments());
        }

        this.buildDirectoryHierarchy(category);
        System.out.println(this.directoryHierarchy);
    }

    public void buildDirectoryHierarchy(Category category) {
        directoryHierarchy = String.format("%s/" + directoryHierarchy, category.getName());
        if (category.getCategoryHierarchy() != null) {
            this.buildDirectoryHierarchy(category.getCategoryHierarchy());
        }
    }

    public static CategoryDTO ofEntity(Category category) {
        return new CategoryDTO(category);
    }

    public static List<CategoryDTO> ofEntities(List<Category> categorys) {
        return categorys.stream().map(CategoryDTO::new).collect(Collectors.toList());
    }

}
