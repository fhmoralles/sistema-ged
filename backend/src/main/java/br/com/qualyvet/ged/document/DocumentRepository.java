package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import com.querydsl.jpa.impl.JPAQuery;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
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

    DocumentRepository() {
        super(Document.class, DOCUMENT);
    }

    public List<Document> filter(DocumentFilter filters) {
        return searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
            DOCUMENT.client.socialName, DOCUMENT.createdBy.name, DOCUMENT.updatedBy.name)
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
    
    public PaginationDTO<DocumentBasicDTO> filterPagination(DocumentFilter filters) {
        
        System.out.println(filters);
        //if (filters.getClientsId().isEmpty()) {
        //    filters.setClientsId(null);
        //}

        System.out.println(filters.getOnlyWithoutClient() != null && !filters.getOnlyWithoutClient());
        System.out.println(filters.getOnlyWithoutClient() != null && filters.getOnlyWithoutClient());
        JPAQuery query = searchQuery(filters.getSearch(), DOCUMENT.name, DOCUMENT.category.name,
                DOCUMENT.client.socialName, DOCUMENT.createdBy.name)
            //.where(Queries.optional(DOCUMENT.category.id::eq, filters.getCategoryId()))
            //.where(filters.getOnlyWithoutClient() != null
            //    && filters.getOnlyWithoutClient() ? DOCUMENT.client.isNull() : null)
            //.where(filters.getOnlyWithoutClient() != null
            //    && !filters.getOnlyWithoutClient() ? DOCUMENT.client.isNotNull() : null)
            //.where(Queries.optional(DOCUMENT.client.id::in, filters.getClientsId()))
            .orderBy(DOCUMENT.name.asc())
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
