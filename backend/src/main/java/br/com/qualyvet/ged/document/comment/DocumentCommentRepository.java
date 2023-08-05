package br.com.qualyvet.ged.document.comment;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentCommentRepository extends CrudEntityRepository<DocumentComment> {

    private static final QDocumentComment DOCUMENT_COMMENT = QDocumentComment.documentComment;

    DocumentCommentRepository() {
        super(DocumentComment.class, DOCUMENT_COMMENT);
    }

    public List<DocumentComment> filterCommentsByDocumentAndCommentReplyIsNull(DocumentCommentFilter filters) {
        return entityQuery()
            .where(DOCUMENT_COMMENT.document.id.eq(filters.getDocumentId()))
            .where(DOCUMENT_COMMENT.commentAnswered.isNull())
            .orderBy(DOCUMENT_COMMENT.createdAt.desc())
            .fetch();
    }

    public List<DocumentComment> filter(DocumentCommentFilter filters) {
        return entityQuery()
            .orderBy(DOCUMENT_COMMENT.createdAt.desc())
            .fetch();
    }

}
