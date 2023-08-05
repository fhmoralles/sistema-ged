package br.com.qualyvet.ged.document.file.notified;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileNotifiedRepository extends CrudEntityRepository<DocumentFileNotified> {

    private static final QDocumentFileNotified DOCUMENT_FILE_NOTIFIED = QDocumentFileNotified.documentFileNotified;

    DocumentFileNotifiedRepository() {
        super(DocumentFileNotified.class, DOCUMENT_FILE_NOTIFIED);
    }

    public List<DocumentFileNotified> filterByFile(long fileId) {
        return listWhere(DOCUMENT_FILE_NOTIFIED.documentFile.id.eq(fileId));
    }

    public DocumentFileNotified filterByFileAndUser(long fileId, long userId) {
        return findOneWhere(DOCUMENT_FILE_NOTIFIED.documentFile.id.eq(fileId), 
                DOCUMENT_FILE_NOTIFIED.user.id.eq(userId));
    }
}
