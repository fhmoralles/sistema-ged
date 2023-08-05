package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
public class CategoryFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    @QueryParam("type")
    @Setter
    private CategoryType type;

    public CategoryFilter() {
    }

    public CategoryFilter(CategoryType type) {
        this.type = type;
    }
}
