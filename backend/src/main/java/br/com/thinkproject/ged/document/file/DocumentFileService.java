package br.com.thinkproject.ged.document.file;

import br.com.thinkproject.ged.auth.CurrentUser;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import br.com.thinkproject.ged.sysfile.SysFile;
import br.com.thinkproject.ged.sysfile.SysFileService;
import br.com.thinkproject.ged.user.User;
import br.com.thinkproject.ged.user.UserRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.transaction.Transactional.TxType;

@ApplicationScoped
@Transactional
public class DocumentFileService {

    @Inject
    DocumentFileRepository documentFileRepository;

    @Inject
    SysFileService fileService;

    public DocumentFile findByIdOrThrow(Long id) {
        return documentFileRepository.findByIdOptional(id)
            .orElseThrow(() -> new BusinessException("Anexo do arquivo não encontrado"));
    }

    public List<DocumentFile> filterByDocument(Long documentId) {
        return documentFileRepository.filterByDocument(documentId);
    }

    public DocumentFile filterByDocumentAndFile(Long documentId, Long fileId) {
        return documentFileRepository.filterByDocumentAndFile(documentId, fileId);
    }

    public DocumentFile createOrUpdate(Long documentId, Long sysFileId) {
        DocumentFile documentFile = documentFileRepository.filterByDocumentAndFile(documentId, sysFileId);

        if (documentFile == null) {
            return create(documentId, sysFileId);
        }

        return update(documentFile, sysFileId);
    }

    public DocumentFile create(Long documentId, Long sysFileId) {

        SysFile file = fileService.findByIdOrThrow(sysFileId);
        DocumentFile documentFile = new DocumentFile(documentId, file);

        return documentFileRepository.persist(documentFile);
    }


    public DocumentFile update(DocumentFile documentFile, Long sysFileId) {

        SysFile file = fileService.findByIdOrThrow(sysFileId);
        documentFile.update(file);

        return documentFileRepository.persist(documentFile);
    }

    public void delete(long documentFileId) {
        DocumentFile documentFile = findByIdOrThrow(documentFileId);
        documentFileRepository.delete(documentFile);
        fileService.delete(documentFile.getFile().getId());
    }

    @Transactional(value = TxType.REQUIRES_NEW)
    public void deleteByDocument(long documentId) {
        List<DocumentFile> documentFileList = this.filterByDocument(documentId);
        for (DocumentFile documentFile : documentFileList) {
            System.out.println("deleteByDocument -> documentFile -> " + documentFile.getId());
            documentFileRepository.delete(documentFile);
        }
    }

}
