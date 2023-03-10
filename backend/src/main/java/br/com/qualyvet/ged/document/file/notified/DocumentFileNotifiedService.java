package br.com.qualyvet.ged.document.file.notified;

import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.sysfile.SysFile;
import br.com.qualyvet.ged.user.User;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileNotifiedService {

    @Inject
    DocumentFileNotifiedRepository documentFileNotifiedRepository;

    public DocumentFileNotified findByIdOrThrow(Long id) {
        return documentFileNotifiedRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Arquivo não encontrado"));
    }

    public DocumentFileNotified create(DocumentFile documentFile, User user) {
        DocumentFileNotified documentFileNotified =
            new DocumentFileNotified(documentFile.getId(), user.getId());

        return documentFileNotifiedRepository.persist(documentFileNotified);
    }
}
