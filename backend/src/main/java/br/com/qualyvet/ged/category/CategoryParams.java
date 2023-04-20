package br.com.qualyvet.ged.category;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryParams {

    @NotBlank
    private String name;

    private CategoryType type;

    private Long categoryHierarchyId;

    private Integer order;
    
}
