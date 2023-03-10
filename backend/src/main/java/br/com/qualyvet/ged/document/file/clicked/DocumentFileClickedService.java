package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DocumentFileClickedService {

    @Inject
    DocumentFileClickedRepository documentFileClickedRepository;

    public DocumentFileClicked findByIdOrThrow(Long id) {
        return documentFileClickedRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Arquivo não encontrado"));
    }
}
