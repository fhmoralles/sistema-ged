package br.com.qualyvet.ged.document.file.user;

import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileRepository;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileUserService {

    @Inject
    DocumentFileUserRepository documentFileUserRepository;

    public DocumentFileUser findByIdOrThrow(Long id) {
        return documentFileUserRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Arquivo não encontrado"));
    }
}
