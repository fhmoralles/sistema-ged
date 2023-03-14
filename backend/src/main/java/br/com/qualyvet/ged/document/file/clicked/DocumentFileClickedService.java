package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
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
    @CurrentUser
    User user;

    public DocumentFileClicked findByIdOrThrow(Long id) {
        return documentFileClickedRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Arquivo não encontrado"));
    }

    public DocumentFileClicked create(Long documentFileId) {
        DocumentFile documentFile = documentFileService.findByIdOrThrow(documentFileId);

        DocumentFileClicked documentFileClicked =
            new DocumentFileClicked(documentFile.getId(), user.getId());

        return documentFileClickedRepository.persist(documentFileClicked);
    }
}
