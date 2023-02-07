package br.com.thinkproject.ged.category;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategorySelectTreeDTO {

    public Long key;
    private String title;
    private List<CategorySelectTreeDTO> children;

    public CategorySelectTreeDTO(Category category) {
        this.key = category.getId();
        this.title = category.getName();

        if (!category.getCategoriesChilds().isEmpty()) {
            category.getCategoriesChilds().sort(Category::compareTo);
            this.children = ofEntities(category.getCategoriesChilds());
        }
    }

    public static List<CategorySelectTreeDTO> ofEntities(List<Category> categorys) {
        return categorys.stream().map(CategorySelectTreeDTO::new).collect(Collectors.toList());
    }

}
