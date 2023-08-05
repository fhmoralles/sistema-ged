package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileClickedService {

    @Inject
    DocumentFileClickedRepository documentFileClickedRepository;

    @Inject
    DocumentFileService documentFileService;
    
    @Inject
    UserService userService;
    
    @Inject
    @CurrentUser
    User user;

    public DocumentFileClicked findByIdOrThrow(Long id) {
        return documentFileClickedRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Documento não encontrado"));
    }

    public List<DocumentFileClicked> filterByFile(Long fileId) {
        return documentFileClickedRepository.filterByFile(fileId);
    }
    
    public DocumentFileClicked create(Long documentFileId) {
        DocumentFile documentFile = documentFileService.findByIdOrThrow(documentFileId);

        User userClicked = userService.findByIdOrThrow(user.getId());
        DocumentFileClicked documentFileClicked =
            new DocumentFileClicked(documentFile, userClicked);

        return documentFileClickedRepository.persist(documentFileClicked);
    }
}
