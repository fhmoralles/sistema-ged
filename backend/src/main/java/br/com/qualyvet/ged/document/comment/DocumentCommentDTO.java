package br.com.qualyvet.ged.document.comment;

import br.com.qualyvet.ged.document.DocumentBasicDTO;
import br.com.qualyvet.ged.user.UserBasicDTO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentCommentDTO {

    public Long id;
    private String comment;
    private DocumentBasicDTO document;
    private UserBasicDTO createdBy;
    private LocalDateTime createAt;

    private List<DocumentCommentDTO> answersList = new ArrayList<>();

    public DocumentCommentDTO(DocumentComment documentComment) {
        this.id = documentComment.getId();
        this.comment = documentComment.getComment();
        this.document = new DocumentBasicDTO(documentComment.getDocument());

        if (!documentComment.getAnswersList().isEmpty()) {
            this.answersList = ofEntities(documentComment.getAnswersList());
        }

        this.createdBy = new UserBasicDTO(documentComment.getCreatedBy());
        this.createAt = documentComment.getCreatedAt();
    }

    public static DocumentCommentDTO ofEntity(DocumentComment documentComment) {
        return new DocumentCommentDTO(documentComment);
    }

    public static List<DocumentCommentDTO> ofEntities(List<DocumentComment> documentComments) {
        return documentComments.stream().map(DocumentCommentDTO::new).collect(Collectors.toList());
    }

}
