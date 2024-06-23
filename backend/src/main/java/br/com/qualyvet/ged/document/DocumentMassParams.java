package br.com.qualyvet.ged.document;

import java.util.List;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class DocumentMassParams {

    private List<Long> documentsId;

    private Long categoryId;

}
