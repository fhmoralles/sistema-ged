package br.com.qualyvet.ged.user.category;

import br.com.qualyvet.ged.category.Category;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UserCategoryParams {

    @NotNull
    private Long id;

    @NotNull
    private Category category;

    public UserCategoryParams(Category category) {
        this.category = category;
    }
}
