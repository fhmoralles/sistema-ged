package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import java.util.List;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
public class DocumentFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    @QueryParam("categoryId")
    private Long categoryId;

    @QueryParam("onlyWithoutClient")
    private Boolean onlyWithoutClient;

    @QueryParam("clientsId")
    @Setter
    private List<Long> clientsId;
    
    public String getSearch() {
        return "%" + search + "%";
    }
}
