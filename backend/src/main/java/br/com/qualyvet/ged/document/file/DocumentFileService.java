package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.sysfile.SysFile;
import br.com.qualyvet.ged.sysfile.SysFileService;
import java.time.LocalDateTime;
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

    public List<DocumentFile> filterByDocumentAndNotifiedNullAndUploadAfterCreated(
        Long documentId, LocalDateTime createdAt) {
        return documentFileRepository.filterByDocumentAndNotifiedNullAndUploadAfterCreated(documentId, createdAt);
    }

    /*
     * Arquivos que foram feitos UPLODAD mas não foram notificados ainda para todos os uduários
     */
    public List<DocumentFile> filterUploadedAndNotNotifiedwithClient() {
        return documentFileRepository.filterUploadedAndNotNotifiedwithClient();
    }
    
    public DocumentFile createOrUpdate(Document document, Long sysFileId) {
        DocumentFile documentFile = documentFileRepository.filterByDocumentAndFile(document.getId(), sysFileId);

        if (documentFile == null) {
            return create(document, sysFileId);
        }

        return update(documentFile, sysFileId);
    }

    public DocumentFile create(Document document, Long sysFileId) {

        SysFile file = fileService.findByIdOrThrow(sysFileId);
        DocumentFile documentFile = new DocumentFile(document, file);

        return persist(documentFile);
    }

    public DocumentFile update(DocumentFile documentFile, Long sysFileId) {

        SysFile file = fileService.findByIdOrThrow(sysFileId);
        documentFile.update(file);

        return persist(documentFile);
    }

    public DocumentFile persist(DocumentFile documentFile) {
        return documentFileRepository.persist(documentFile);
    }

    public DocumentFile merge(DocumentFile documentFile) {
        return documentFileRepository.merge(documentFile);
    }
    
    public void delete(long documentFileId) {
        System.out.println("DocumentFileService -> delete ->" + documentFileId);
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
