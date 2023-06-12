package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.category.CategoryBasicDTO;
import br.com.qualyvet.ged.client.ClientBasicDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentBasicDTO {

    public Long id;
    private String name;
    private CategoryBasicDTO category;
    private ClientBasicDTO client;
    private String createdBy;
    private String updatedBy;

    public DocumentBasicDTO(Document document) {
        this.id = document.getId();
        this.name = document.getName();
        this.category = new CategoryBasicDTO(document.getCategory());
        if (document.getClient() != null) {
            this.client = new ClientBasicDTO(document.getClient());
        }
        this.createdBy = document.getCreatedBy().getName();

        if (document.getUpdatedBy() != null) {
            this.updatedBy = document.getUpdatedBy().getName();
        }

    }

    public static DocumentBasicDTO ofEntity(Document document) {
        return new DocumentBasicDTO(document);
    }

    public static List<DocumentBasicDTO> ofEntities(List<Document> documents) {
        return documents.stream().map(DocumentBasicDTO::new).collect(Collectors.toList());
    }

}
