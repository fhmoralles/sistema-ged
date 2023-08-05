package br.com.qualyvet.ged.client;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class ClientFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    private Long subjectId;
    
    public ClientFilter() {
    }
}
