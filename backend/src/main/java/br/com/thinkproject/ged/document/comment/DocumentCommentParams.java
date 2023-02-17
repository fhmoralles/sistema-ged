package br.com.thinkproject.ged.document.comment;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DocumentCommentParams {

    @NotBlank
    private String comment;
    private Long documentId;

}
