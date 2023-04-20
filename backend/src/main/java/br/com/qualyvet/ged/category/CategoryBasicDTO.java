package br.com.qualyvet.ged.category;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategoryBasicDTO implements Comparable<CategoryBasicDTO> {

    public Long id;
    private String name;
    private String type;
    private Integer order;
    private CategoryBasicDTO categoryHierarchy;

    private String directoryHierarchy = "";

    public CategoryBasicDTO(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.type = category.getType().toString();
        this.order = category.getOrder();

        if (category.getCategoryHierarchy() != null) {
            this.categoryHierarchy = new
                CategoryBasicDTO(category.getCategoryHierarchy());
        }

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
        List<CategoryBasicDTO> dtos = categorys.stream().map(CategoryBasicDTO::new).collect(Collectors.toList());
        Collections.sort(dtos);
        return dtos;
    }

    @Override
    public int compareTo(CategoryBasicDTO o) {
        return this.getOrder().compareTo(o.getOrder());
    }

}
