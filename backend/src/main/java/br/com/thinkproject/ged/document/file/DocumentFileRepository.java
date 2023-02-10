package br.com.thinkproject.ged.document.file;

import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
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
        return listWhere(DOCUMENT_FILE.documentId.eq(documentId));
    }

    public DocumentFile filterByDocumentAndFile(long documentId, long fileId) {
        return findOneWhere(DOCUMENT_FILE.documentId.eq(documentId), DOCUMENT_FILE.file.id.eq(fileId));
    }
}
