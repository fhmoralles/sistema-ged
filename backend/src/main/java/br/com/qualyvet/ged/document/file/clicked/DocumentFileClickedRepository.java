package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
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
        return entityQuery()
                .where(DOCUMENT_FILE_CLICKED.documentFile.id.eq(fileId))
                .orderBy(DOCUMENT_FILE_CLICKED.clickedAt.desc())
                .fetch();
        
    }

    public DocumentFileClicked filterByFileAndUser(long fileId, long userId) {
        return findOneWhere(DOCUMENT_FILE_CLICKED.documentFile.id.eq(fileId), 
                DOCUMENT_FILE_CLICKED.user.id.eq(userId));
    }

    public List<DocumentFileClicked> filterByReporAccess(Long categoryId, Long clientId, 
            LocalDate accessStart, LocalDate accessEnd) {
        return entityQuery()
            //.where(Queries.optional(DOCUMENT_FILE_CLICKED.documentFile.document.category.id::eq, categoryId))
            //.where(Queries.optional(DOCUMENT_FILE_CLICKED.documentFile.document.client.id::eq, clientId))
            .orderBy(DOCUMENT_FILE_CLICKED.id.desc())
            .fetch()
            .stream()
            .filter(documentFileClicked -> 
                this.applyFilter(documentFileClicked, 
                        categoryId, clientId, 
                        accessStart, accessEnd))
            .collect(Collectors.toList());

    }

    private boolean applyFilter(DocumentFileClicked documentFileClicked, 
            Long categoryId, Long clientId,
            LocalDate accessStart, LocalDate accessEnd) {

        if (documentFileClicked.getDocumentFile().getDocument().getClient() == null) {
            return false;
        }

        //Category
        if (categoryId != null) {
            if (!documentFileClicked.getDocumentFile().getDocument().getCategory().getId().equals(categoryId)) {
                return false;
            }
        }

        //Client
        if (clientId != null) {
            if (documentFileClicked.getDocumentFile().getDocument().getClient() != null
                && !documentFileClicked.getDocumentFile().getDocument().getClient().getId().equals(clientId)) {
                return false;
            }
        }

        //Period
        if (accessStart == null || accessEnd == null) {
            return true;
        }

        LocalDate filterDate = documentFileClicked.getClickedAt().toLocalDate();
        LocalDate dateStart = accessStart.minusDays(1L);
        LocalDate dateEnd = accessEnd.plusDays(1L);

        return filterDate.isAfter(dateStart) && filterDate.isBefore(dateEnd);

    }

}
