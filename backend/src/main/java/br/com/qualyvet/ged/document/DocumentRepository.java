package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.IOUtils;

@ApplicationScoped
@Transactional
public class DocumentRepository extends CrudEntityRepository<Document> {

    private static final QDocument DOCUMENT = QDocument.document;

    private static Integer NUMBER_23 = 23;
    private static Integer NUMBER_59 = 59;
    
    DocumentRepository() {
        super(Document.class, DOCUMENT);
    }

    public List<Document> filter(DocumentFilter filters) {
        return searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
            DOCUMENT.client.socialName, DOCUMENT.createdBy.name)
            .orderBy(DOCUMENT.id.asc())
            .fetch();
    }

    public List<Document> listAll() {
        return entityQuery()
            .orderBy(DOCUMENT.id.asc())
            .fetch();
    }

    public List<Document> listByClient(Long clientId) {
        return entityQuery()
            .where(DOCUMENT.client.id.eq(clientId))
            .orderBy(DOCUMENT.id.asc())
            .fetch();
    }
    
    public List<Document> filterCategory(DocumentFilter filters) {
        
        if (filters.getClientsId().isEmpty()) {
            filters.setClientsId(null);
        }

        return entityQuery()
            .where(Queries.optional(DOCUMENT.category.id::eq, filters.getCategoryId()))
            .where(filters.getOnlyWithoutClient() != null
                && filters.getOnlyWithoutClient() ? DOCUMENT.client.isNull() : null)
            .where(filters.getOnlyWithoutClient() != null
                && !filters.getOnlyWithoutClient() ? DOCUMENT.client.isNotNull() : null)
            .where(Queries.optional(DOCUMENT.client.id::in, filters.getClientsId()))
            .orderBy(DOCUMENT.id.asc())
            .fetch();
    }
    
    public PaginationDTO<DocumentFullDTO> filterPagination(DocumentFilter filters) {
        
        System.out.println(filters.getDateStart());
        System.out.println(filters.getDateEnd());
        
        LocalDateTime dateStart = filters.getDateStart() != null 
                ? filters.getDateStart().toLocalDate().atTime(0, 0, 0)
                : LocalDate.now().atTime(0, 0, 0);
        LocalDateTime dateEnd = filters.getDateEnd() != null 
                ? filters.getDateEnd().toLocalDate().atTime(NUMBER_23, NUMBER_59, NUMBER_59)
                : LocalDate.now().atTime(NUMBER_23, NUMBER_59, NUMBER_59);
        
        JPAQuery query = searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
                DOCUMENT.createdBy.name)
            .where(filters.getClientsId() != null && filters.getClientsId().size() > 0
                ? Queries.optional(DOCUMENT.client.id::in, filters.getClientsId()) : null)
            .where(filters.getUserId() != null
                ? checkUserFilter(filters.getUserId()) : null)
            .where(filters.getDateStart() != null
                ? DOCUMENT.createdAt.between(dateStart, dateEnd)
                : null)
            .orderBy(DOCUMENT.updatedAt.desc())
            .limit(filters.getPageSize())
            .offset((filters.getPageIndex() - 1) * filters.getPageSize());

        long total = query.fetchCount();
        List<Document> documents = query.fetch();
        List<DocumentFullDTO> documentDTOs = DocumentFullDTO.ofEntities(documents);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, documentDTOs);
    }

    private Predicate checkUserFilter(Long userId) {
        return DOCUMENT.createdBy.id.eq(userId)
            .or(DOCUMENT.updatedBy.id.eq(userId));
    }

    public PaginationDTO<DocumentBasicDTO> filterPaginationByLoggedInUserClients(DocumentFilter filters) {
        JPAQuery query = searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.files.any().file.name)
            .where(Queries.optional(DOCUMENT.client.id::in, filters.getClientsId()))
            .orderBy(DOCUMENT.id.asc())
            .limit(filters.getPageSize())
            .offset((filters.getPageIndex() - 1) * filters.getPageSize());

        long total = query.fetchCount();
        List<Document> documents = query.fetch();
        List<DocumentBasicDTO> documentDTOs = DocumentBasicDTO.ofEntities(documents);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, documentDTOs);
    }

    public List<Document> filterByClient(long clientId) {
        return listWhere(DOCUMENT.client.id.eq(clientId));
    }

    public void createZipFile(String fileZippedName, List<File> files) {
        // Create zip file stream.
        try (ZipArchiveOutputStream archive = new ZipArchiveOutputStream(new FileOutputStream(fileZippedName))) {
            File folderToZip = new File("compress-me");

            files.stream().forEach(fileMatch -> {
                ZipArchiveEntry entryOne = new ZipArchiveEntry(fileMatch, fileMatch.toString());
                try (FileInputStream fis = new FileInputStream(fileMatch)) {
                    archive.putArchiveEntry(entryOne);
                    IOUtils.copy(fis, archive);
                    archive.closeArchiveEntry();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // Complete archive entry addition.
            archive.finish();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
