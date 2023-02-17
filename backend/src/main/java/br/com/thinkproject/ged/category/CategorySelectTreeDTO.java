package br.com.thinkproject.ged.category;

import br.com.thinkproject.ged.document.DocumentBasicDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategorySelectTreeDTO {

    public Long key;
    private String title;
    private List<CategorySelectTreeDTO> children;

    private Boolean disabled = false;

    private List<DocumentBasicDTO> documents;

    public CategorySelectTreeDTO(Category category) {
        this.key = category.getId();
        this.title = category.getName();

        if (!category.getCategoriesChilds().isEmpty()) {
            category.getCategoriesChilds().sort(Category::compareTo);
            this.children = ofEntities(category.getCategoriesChilds());
        }

        if (!category.getDocuments().isEmpty()) {
            this.documents = DocumentBasicDTO
                .ofEntities(category.getDocuments());
        }
    }

    public static List<CategorySelectTreeDTO> ofEntities(List<Category> categorys) {
        return categorys.stream().map(CategorySelectTreeDTO::new).collect(Collectors.toList());
    }

}
