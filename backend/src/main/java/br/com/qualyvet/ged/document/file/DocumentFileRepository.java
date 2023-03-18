package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.time.LocalDateTime;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileRepository extends CrudEntityRepository<DocumentFile> {

    private static final QDocumentFile DOCUMENT_FILE = QDocumentFile.documentFile;

    DocumentFileRepository() {
        super(DocumentFile.class, DOCUMENT_FILE);
    }

    public List<DocumentFile> filterByDocument(long documentId) {
        return listWhere(DOCUMENT_FILE.document.id.eq(documentId));
    }

    public List<DocumentFile> filterByNotNotified() {
        return listWhere(DOCUMENT_FILE.notifiedAt.isNull(), DOCUMENT_FILE.document.client.isNotNull());
    }

    public DocumentFile filterByDocumentAndFile(long documentId, long fileId) {
        return findOneWhere(DOCUMENT_FILE.document.id.eq(documentId), DOCUMENT_FILE.file.id.eq(fileId));
    }

    public List<DocumentFile> filterByDocumentAndNotifiedNullAndUploadAfterCreated(long documentId,
                                                                                   LocalDateTime createdAt) {
        return listWhere(DOCUMENT_FILE.document.id.eq(documentId),
            DOCUMENT_FILE.notifiedAt.isNull(),
            DOCUMENT_FILE.uploadedAt.after(createdAt));
    }

    public List<DocumentFile> filterByDocumentAndNotClicked(long documentId, LocalDateTime createdAt) {
        return listWhere(DOCUMENT_FILE.document.id.eq(documentId),
            DOCUMENT_FILE.clicksList.isEmpty(),
            DOCUMENT_FILE.uploadedAt.after(createdAt));
    }

}
