package br.com.qualyvet.ged.subject;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class SubjectFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    public SubjectFilter() {
    }

}
