package br.com.thinkproject.ged.document;

import br.com.thinkproject.ged.auth.CurrentUser;
import br.com.thinkproject.ged.category.Category;
import br.com.thinkproject.ged.category.CategoryService;
import br.com.thinkproject.ged.client.Client;
import br.com.thinkproject.ged.client.ClientService;
import br.com.thinkproject.ged.document.file.DocumentFile;
import br.com.thinkproject.ged.document.file.DocumentFileService;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import br.com.thinkproject.ged.infra.util.PaginationDTO;
import br.com.thinkproject.ged.sysfile.SysFile;
import br.com.thinkproject.ged.sysfile.SysFileService;
import br.com.thinkproject.ged.user.User;
import br.com.thinkproject.ged.user.UserService;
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

    public Document findByIdOrThrow(long documentId) {
        return documentRepository.findByIdOptional(documentId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public List<Document> filter(DocumentFilter filters) {
        return documentRepository.filter(filters);
    }

    public PaginationDTO<DocumentBasicDTO> filterPagination(DocumentFilter filters) {
        return documentRepository.filterPagination(filters);
    }

    public Document create(DocumentParams params) {

        System.out.println(this.user.getId());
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
            userLogged
        );

        document = documentRepository.persist(document);
        extractedUpdateReferences(params, document);

        return document;
    }

    public Document persist(Document document) {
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
            userLogged
        );
        extractedUpdateReferences(params, document);

        return documentRepository.persist(document);
    }

    private void extractedUpdateReferences(DocumentParams params, Document document) {

         Long mbTotal = sysFileService.fetchTotalSizeOfFiles(params.getSysFilesId()) / (1024 * 1024);

         if (mbTotal > 150) {
            throw new BusinessException("Atingiu o limite de 150mb em arquivos!");
        }

        for (DocumentFile documentFile : document.getFiles()) {
            if (params.getSysFilesId().stream()
                .filter(fId -> fId == documentFile.getFile().getId())
                .collect(Collectors.toList()).isEmpty()) {
                documentFileService.delete(documentFile.getId());
            }
        }

        params.getSysFilesId()
            .forEach(sysId -> documentFileService.createOrUpdate(document.getId(), sysId));

    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long documentId) {
        documentFileService.deleteByDocument(documentId);

        Document document = findByIdOrThrow(documentId);
        documentRepository.delete(document);
    }
}
