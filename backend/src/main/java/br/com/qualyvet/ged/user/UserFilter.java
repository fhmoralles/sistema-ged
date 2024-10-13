package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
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

    @QueryParam("clientId")
    private Long clientId;

    public UserFilter() {
    }

    public UserFilter(Long clientId) {
        this.clientId = clientId;
    }
}
