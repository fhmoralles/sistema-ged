package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.document.DocumentBasicDTO;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryHierarchyFullDTO implements Comparable<CategoryHierarchyFullDTO> {

    public Long id;
    private String name;
    private String type;
    private Integer order;
    private CategoryBasicDTO categoryHierarchy;
    private List<CategoryHierarchyFullDTO> children;
    private List<DocumentBasicDTO> documents;

    private String directoryHierarchy = "";

    public CategoryHierarchyFullDTO(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.type = category.getType().toString();
        this.order = category.getOrder();

        if (category.getCategoryHierarchy() != null) {
            this.categoryHierarchy = new
                CategoryBasicDTO(category.getCategoryHierarchy());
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
        List<CategoryHierarchyFullDTO> dtos = 
                categorys.stream().map(CategoryHierarchyFullDTO::new).collect(Collectors.toList());
        Collections.sort(dtos);
        return dtos;
        
    }

    @Override
    public int compareTo(CategoryHierarchyFullDTO o) {
        return this.getOrder().compareTo(o.getOrder());
    }

}
