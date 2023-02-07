package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class UserFilter extends PaginationFilter {

    @QueryParam("search")
    private String search;

    @QueryParam("userType")
    private UserType userType;

}
