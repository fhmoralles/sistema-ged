package br.com.thinkproject.ged.category;

import br.com.thinkproject.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class CategoryFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    @QueryParam("type")
    private CategoryType type;

}
