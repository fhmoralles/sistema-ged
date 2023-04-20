package br.com.qualyvet.ged.category;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryHierarchyBasicDTO implements Comparable<CategoryHierarchyBasicDTO> {

    public Long id;
    private String name;
    private String type;
    private Integer order;
    private CategoryBasicDTO categoryHierarchy;
    private List<CategoryHierarchyBasicDTO> children;
    //private List<DocumentBasicDTO> documents;

    private String directoryHierarchy = "";

    public CategoryHierarchyBasicDTO(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.type = category.getType().toString();
        this.order = category.getOrder();

        if (category.getCategoryHierarchy() != null) {
            this.categoryHierarchy = new
                CategoryBasicDTO(category.getCategoryHierarchy());
        }

        if (!category.getCategoriesChilds().isEmpty()) {
            category.getCategoriesChilds().sort(Category::compareTo);
            this.children = ofEntities(category.getCategoriesChilds());
        }

        this.buildDirectoryHierarchy(category);
    }

    public void buildDirectoryHierarchy(Category category) {
        directoryHierarchy = String.format("%s/" + directoryHierarchy, category.getName());
        if (category.getCategoryHierarchy() != null) {
            this.buildDirectoryHierarchy(category.getCategoryHierarchy());
        }
    }

    public static CategoryHierarchyBasicDTO ofEntity(Category category) {
        return new CategoryHierarchyBasicDTO(category);
    }

    public static List<CategoryHierarchyBasicDTO> ofEntities(List<Category> categorys) {
        List<CategoryHierarchyBasicDTO> dtos = 
                categorys.stream().map(CategoryHierarchyBasicDTO::new).collect(Collectors.toList());
        Collections.sort(dtos);
        return dtos;
    }

    @Override
    public int compareTo(CategoryHierarchyBasicDTO o) {
        return this.getOrder().compareTo(o.getOrder());
    }
    
}
