package br.com.thinkproject.ged.document;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentBasicDTO {

    public Long id;
    private String name;
    private String category;
    private String client;
    private String createdBy;
    private String updatedBy;

    public DocumentBasicDTO(Document document) {
        this.id = document.getId();
        this.name = document.getName();
        this.category = document.getCategory().getName();
        if (document.getClient() != null) {
            this.client = document.getClient().getSocialName();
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
