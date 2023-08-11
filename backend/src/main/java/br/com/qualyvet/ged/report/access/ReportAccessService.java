package br.com.qualyvet.ged.report.access;

import br.com.qualyvet.ged.document.file.clicked.DocumentFileClicked;
import br.com.qualyvet.ged.document.file.clicked.DocumentFileClickedRepository;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotified;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotifiedRepository;
import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.BeanParam;

@ApplicationScoped
@Transactional
public class ReportAccessService {

    @Inject
    DocumentFileClickedRepository documentFileClickedRepository;

    @Inject
    DocumentFileNotifiedRepository documentFileNotifiedRepository;
    
    public List<ReportAccessDTO> gerenate(@BeanParam @Valid ReportAccessFilter filter) {
        
        List<ReportAccessDTO> dtos = new ArrayList<>();
        List<DocumentFileClicked> filesClicked = documentFileClickedRepository.filterByReporAccess(
            filter.getCategoryId(),
            filter.getClientId(),
            filter.getAccessStart(),
            filter.getAccessEnd()
        );
        
        System.out.println(filesClicked.size());
        for (DocumentFileClicked documentFileClicked: filesClicked) {
            
            DocumentFileNotified documentFileNotified = documentFileNotifiedRepository.filterByFileAndUser(
                    documentFileClicked.getDocumentFile().getId(),
                    documentFileClicked.getUser().getId());
            
            
            
            ReportAccessDTO dto = new ReportAccessDTO(
                documentFileClicked.getDocumentFile().getDocument().getClient().getSocialName(),
                documentFileClicked.getDocumentFile().getDocument().getFullPath(),
                documentFileClicked.getDocumentFile().getFile().getName(),
                documentFileClicked.getDocumentFile().getFile().getCreatedAt(),
                documentFileClicked.getUser().getName(),
                documentFileNotified != null 
                    ? documentFileNotified.getNotifiedAt() 
                    : null,
                documentFileClicked.getClickedAt()
            );

            dtos.add(dto);
        }
        
        return dtos;

    }
}
