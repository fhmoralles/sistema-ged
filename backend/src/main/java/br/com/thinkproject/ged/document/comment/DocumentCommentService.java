package br.com.thinkproject.ged.document.comment;

import br.com.thinkproject.ged.auth.CurrentUser;
import br.com.thinkproject.ged.document.Document;
import br.com.thinkproject.ged.document.DocumentService;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import br.com.thinkproject.ged.user.User;
import br.com.thinkproject.ged.user.UserService;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentCommentService {

    @Inject
    DocumentCommentRepository documentCommentRepository;

    @Inject
    DocumentService documentService;

    @Inject
    UserService userService;

    @Inject
    @CurrentUser
    User user;

    public DocumentComment findByIdOrThrow(long documentCommentId) {
        return documentCommentRepository.findByIdOptional(documentCommentId)
            .orElseThrow(() -> new BusinessException("Comentário não encontrado"));
    }

    public List<DocumentComment> filter(DocumentCommentFilter filters) {
        return documentCommentRepository.filter(filters);
    }

    public List<DocumentComment> filterFirstLevel(DocumentCommentFilter filters) {
        return documentCommentRepository.filterCommentsByDocumentAndCommentReplyIsNull(filters);
    }

    public DocumentComment create(DocumentCommentParams params) {

        User userLogged = userService.findByIdOrThrow(this.user.getId());

        Document document = documentService.findByIdOrThrow(params.getDocumentId());

        DocumentComment documentComment = new DocumentComment(params.getComment(),
            document, userLogged);

        documentComment = documentCommentRepository.persist(documentComment);

        return documentComment;
    }

    public DocumentComment persist(DocumentComment documentComment) {
        return documentCommentRepository.persist(documentComment);
    }

    public DocumentComment update(long documentCommentId, DocumentCommentParams params) {

        DocumentComment documentComment = findByIdOrThrow(documentCommentId);

        documentComment.update(
            params.getComment()
        );
        return documentCommentRepository.persist(documentComment);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long documentCommentId) {
        DocumentComment documentComment = findByIdOrThrow(documentCommentId);
        documentCommentRepository.delete(documentComment);
    }
}
