package br.com.qualyvet.ged.document.file.user;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileUserRepository extends CrudEntityRepository<DocumentFileUser> {

    private static final QDocumentFileUser DOCUMENT_FILE_USER = QDocumentFileUser.documentFileUser;

    DocumentFileUserRepository() {
        super(DocumentFileUser.class, DOCUMENT_FILE_USER);
    }

    public List<DocumentFileUser> filterByFile(long fileId) {
        return listWhere(DOCUMENT_FILE_USER.fileId.eq(fileId));
    }

    public DocumentFileUser filterByFileAndUser(long fileId, long userId) {
        return findOneWhere(DOCUMENT_FILE_USER.fileId.eq(fileId), DOCUMENT_FILE_USER.user.id.eq(userId));
    }
}
