package br.com.thinkproject.ged.document;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.thinkproject.ged.infra.util.PaginationDTO;
import com.querydsl.core.types.dsl.StringPath;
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

        JPAQuery query = searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
            DOCUMENT.client.socialName, DOCUMENT.createdBy.name, DOCUMENT.updatedBy.name)
            .where(Queries.optional(DOCUMENT.category.id::eq, filters.getCategoryId()))
            .orderBy(DOCUMENT.id.asc());

        long total = query.fetchCount();
        List<Document> documents = query.fetch();
        List<DocumentBasicDTO> documentDTOs = DocumentBasicDTO.ofEntities(documents);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, documentDTOs);
    }

}
