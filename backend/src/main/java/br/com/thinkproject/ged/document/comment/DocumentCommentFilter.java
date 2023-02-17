package br.com.thinkproject.ged.document.comment;

import br.com.thinkproject.ged.infra.util.PaginationFilter;
import javax.ws.rs.QueryParam;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class DocumentCommentFilter extends PaginationFilter {

    @QueryParam("documentId")
    private Long documentId;

}
