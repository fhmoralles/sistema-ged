package br.com.qualyvet.ged.document.file.clicked;

import br.com.qualyvet.ged.user.UserBasicDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentFileClickedDTO {

    private Long id;
    private UserBasicDTO user;
    private LocalDateTime clickedAt;

    public DocumentFileClickedDTO(DocumentFileClicked documentFileClicked) {
        this.id = documentFileClicked.getId();
        this.user = UserBasicDTO.ofEntity(documentFileClicked.getUser());
        this.clickedAt = documentFileClicked.getClickedAt();
    }
    
    public static List<DocumentFileClickedDTO> ofEntities(List<DocumentFileClicked> clicks) {
        List<DocumentFileClickedDTO> params = clicks.stream()
            .map(DocumentFileClickedDTO::new).collect(Collectors.toList());
        return params;
    }

}
