package br.com.qualyvet.ged.report.access;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import java.time.LocalDate;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class ReportAccessFilter extends PaginationFilter {

    @QueryParam("clientId")
    private Long clientId;
    
    @QueryParam("categoryId")
    private Long categoryId;

    @QueryParam("accessStart")
    private LocalDate accessStart;

    @QueryParam("accessEnd")
    private LocalDate accessEnd;

}
