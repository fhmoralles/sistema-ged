package br.com.thinkproject.ged.client;

import br.com.thinkproject.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class ClientFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

}
