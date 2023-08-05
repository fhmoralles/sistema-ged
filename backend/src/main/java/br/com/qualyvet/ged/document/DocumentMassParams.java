package br.com.qualyvet.ged.document;

import java.util.List;
import lombok.Data;

@Data
public class DocumentMassParams {

    private List<Long> documentsId;

    private Long categoryId;

}
