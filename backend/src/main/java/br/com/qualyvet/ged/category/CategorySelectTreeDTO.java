package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.document.DocumentBasicDTO;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class CategorySelectTreeDTO implements Comparable<CategorySelectTreeDTO> {

    public Long key;
    private String title;
    private Integer order;
    private List<CategorySelectTreeDTO> children;

    private Boolean disabled = false;

    private List<DocumentBasicDTO> documents;

    public CategorySelectTreeDTO(Category category) {
        this.key = category.getId();
        this.title = (category.getType() == CategoryType.LIBRARY ? "[B] " : "[A] ") 
                +  category.getName();
        this.order = category.getOrder();
        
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
        List<CategorySelectTreeDTO> dtos = 
                categorys.stream().map(CategorySelectTreeDTO::new).collect(Collectors.toList());
        Collections.sort(dtos);
        return dtos;
    }

    @Override
    public int compareTo(CategorySelectTreeDTO o) {
        return this.getOrder().compareTo(o.getOrder());
    }

}
