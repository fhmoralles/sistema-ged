package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.category.Category;
import br.com.qualyvet.ged.category.CategoryService;
import br.com.qualyvet.ged.category.CategoryType;
import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.sysfile.SysFileService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentService {

    @Inject
    DocumentRepository documentRepository;

    @Inject
    DocumentFileService documentFileService;

    @Inject
    CategoryService categoryService;

    @Inject
    ClientService clientService;

    @Inject
    SysFileService sysFileService;

    @Inject
    UserService userService;

    @Inject
    @CurrentUser
    User user;

    Integer num1024 = 1024;
    Integer num150 = 150;

    public Document findByIdOrThrow(long documentId) {
        return documentRepository.findByIdOptional(documentId)
            .orElseThrow(() -> new BusinessException("Documento não encontrado"));
    }

    public List<Document> filter(DocumentFilter filters) {
        return documentRepository.filter(filters);
    }

    //public List<Document> listForMassChange(Long clientId) {
    //    return documentRepository.listByClient(clientId);
    //}
    
    public List<Document> filterCategory(DocumentFilter filters) {
        return documentRepository.filterCategory(filters);
    }
    
    public PaginationDTO<DocumentFullDTO> filterPagination(DocumentFilter filters) {
        return documentRepository.filterPagination(filters);
    }

    public PaginationDTO<DocumentBasicDTO> filterPaginationByLoggedInUserClients(DocumentFilter filters) {
        filters.setClientsId(user.getClients().stream().map(c -> c.getClient().getId())
            .collect(Collectors.toList()));
        return documentRepository.filterPaginationByLoggedInUserClients(filters);
    }

    public List<Document> filterByClient(Long clientId) {
        return documentRepository.filterByClient(clientId);
    }

    public Document create(DocumentParams params) {

        User userLogged = userService.findByIdOrThrow(this.user.getId());
        Category category = categoryService.findByIdOrThrow(params.getCategoryId());

        Client client = null;
        if (params.getClientId() != null) {
            client = clientService.findByIdOrThrow(params.getClientId());
        }

        Document document = new Document(
            params.getName(),
            params.getDescription(),
            params.getRevision(),
            category,
            client,
            params.getComments(),
            userLogged,
            params.getNotNotifyUpload(),
            params.getNotNotifySummary()
        );

        document = documentRepository.persist(document);
        extractedUpdateReferences(params, document);

        return document;
    }

    public Document save(Document document) {
        return documentRepository.persist(document);
    }

    public Document update(long documentId, DocumentParams params) {

        Document document = findByIdOrThrow(documentId);
        User userLogged = userService.findByIdOrThrow(this.user.getId());
        Category category = categoryService.findByIdOrThrow(params.getCategoryId());

        Client client = null;
        if (params.getClientId() != null) {
            client = clientService.findByIdOrThrow(params.getClientId());
        }

        document.update(
            params.getName(),
            params.getDescription(),
            params.getRevision(),
            category,
            client,
            params.getComments(),
            userLogged,
            params.getNotNotifyUpload(),
            params.getNotNotifySummary()
        );
        extractedUpdateReferences(params, document);

        return documentRepository.merge(document);
    }

    public void massUpdate(DocumentMassParams params) {

        System.out.println(params);
        for (Long documentId: params.getDocumentsId()) {
            Document document = findByIdOrThrow(documentId);
            User userLogged = userService.findByIdOrThrow(this.user.getId());
            Category category = categoryService.findByIdOrThrow(params.getCategoryId());

            if (!category.getType().equals(CategoryType.COLLECTION)) {
                document.setClient(null);
            }

            document.setCategory(category);
            document.setUpdatedBy(userLogged);
            document.setUpdatedAt(LocalDateTime.now());

            documentRepository.merge(document);
        }
    }

    public File createZipFile(Long documentId) {

        List<File> filesToZip = new ArrayList<>();
        List<DocumentFile> documentFiles = documentFileService.filterByDocument(documentId);
        for (DocumentFile documentFile: documentFiles) {

            if (!documentFile.getFile().getType().equals("mp4")
                && !documentFile.getFile().getType().equals("mov")) {
                File fileS3 = sysFileService.downloadFile(documentFile.getFile());
                if (fileS3 != null) {
                    filesToZip.add(fileS3);
                }
            }
        }

        //
        if (filesToZip.size() > 0) {
            documentRepository.createZipFile("document_" + documentId + ".zip", filesToZip);
            return new File("document_" + documentId + ".zip");
        } else {
            return null;
        }
    }

    private void extractedUpdateReferences(DocumentParams params, Document document) {

        Long mbTotal = sysFileService.fetchTotalSizeOfFiles(params.getSysFilesId());
        if (mbTotal > SysFileService.I_150) {
            throw new BusinessException("Atingiu o limite de 150mb em arquivos!");
        }

        for (DocumentFile documentFile : document.getFiles()) {
            Boolean anyMatch = params.getSysFilesId().stream()
                    .anyMatch(fileId -> fileId.equals(documentFile.getFile().getId()));
            if (!anyMatch) {
                documentFileService.delete(documentFile.getId());
            }
        }

        document.getFiles().clear();
        params.getSysFilesId()
            .forEach(sysId -> documentFileService.createOrUpdate(document, sysId));

    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long documentId) {
        documentFileService.deleteByDocument(documentId);

        Document document = findByIdOrThrow(documentId);
        documentRepository.delete(document);
    }
    
    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void massDelete(String ids) {
        System.out.println(ids);
        String[] arrayIds = ids.split(",");
        for (String id: arrayIds) {
            documentFileService.deleteByDocument(Long.parseLong(id));
            Document document = findByIdOrThrow(Long.parseLong(id));
            documentRepository.delete(document);
        }
    }
    
}
