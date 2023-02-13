package br.com.thinkproject.ged.document;

import br.com.thinkproject.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class DocumentFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    @QueryParam("categoryId")
    private Long categoryId;
}
