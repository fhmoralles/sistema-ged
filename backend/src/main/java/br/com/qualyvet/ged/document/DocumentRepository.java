package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.user.User;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentRepository extends CrudEntityRepository<Document> {

    private static final QDocument DOCUMENT = QDocument.document;

    DocumentRepository() {
        super(Document.class, DOCUMENT);
    }

    public List<Document> filter(DocumentFilter filters) {
        return searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
            DOCUMENT.client.socialName, DOCUMENT.createdBy.name, DOCUMENT.updatedBy.name)
            .orderBy(DOCUMENT.id.asc())
            .fetch();
    }

    public PaginationDTO<DocumentBasicDTO> filterPagination(DocumentFilter filters) {
        if (filters.getClientsId().isEmpty()) {
            filters.setClientsId(null);
        }

        JPAQuery query = searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
            DOCUMENT.createdBy.name)
            .where(Queries.optional(DOCUMENT.category.id::eq, filters.getCategoryId()))
            .where(filters.getOnlyWithoutClient() != null
                && filters.getOnlyWithoutClient() == true ? DOCUMENT.client.isNull() : null)
            .where(filters.getOnlyWithoutClient() != null
                && filters.getOnlyWithoutClient() == false ? DOCUMENT.client.isNotNull() : null)
            .where(Queries.optional(DOCUMENT.client.id::in, filters.getClientsId()))
            .orderBy(DOCUMENT.id.asc());

        long total = query.fetchCount();
        List<Document> documents = query.fetch();
        List<DocumentBasicDTO> documentDTOs = DocumentBasicDTO.ofEntities(documents);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, documentDTOs);
    }

    public List<Document> filterByClient(long clientId) {
        return listWhere(DOCUMENT.client.id.eq(clientId));
    }

}
