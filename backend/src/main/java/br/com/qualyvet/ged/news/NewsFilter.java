package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class NewsFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    private Long clientId;

    private Long subjectId;
    
    public NewsFilter() {
    }

    public NewsFilter(Long clientId) {
        this.clientId = clientId;
    }
}
