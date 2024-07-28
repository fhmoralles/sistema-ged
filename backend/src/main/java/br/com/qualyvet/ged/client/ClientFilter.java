package br.com.qualyvet.ged.client;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
public class ClientFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    private Long subjectId;

    private Long userId;

    private Boolean active;
    
}
