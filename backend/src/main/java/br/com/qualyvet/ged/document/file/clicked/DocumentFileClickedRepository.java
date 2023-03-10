package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileClickedRepository extends CrudEntityRepository<DocumentFileClicked> {

    private static final QDocumentFileClicked DOCUMENT_FILE_CLICKED = QDocumentFileClicked.documentFileClicked;

    DocumentFileClickedRepository() {
        super(DocumentFileClicked.class, DOCUMENT_FILE_CLICKED);
    }

    public List<DocumentFileClicked> filterByFile(long fileId) {
        return listWhere(DOCUMENT_FILE_CLICKED.documentFileId.eq(fileId));
    }

    public DocumentFileClicked filterByFileAndUser(long fileId, long userId) {
        return findOneWhere(DOCUMENT_FILE_CLICKED.documentFileId.eq(fileId), DOCUMENT_FILE_CLICKED.userId.eq(userId));
    }
}
