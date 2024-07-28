package br.com.qualyvet.ged.document;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentMassChangeDTO {

    public Long id;
    private String name;

    public DocumentMassChangeDTO(Document document) {
        this.id = document.getId();
        this.name = document.getName();
    }

    public static DocumentMassChangeDTO ofEntity(Document document) {
        return new DocumentMassChangeDTO(document);
    }

    public static List<DocumentMassChangeDTO> ofEntities(List<Document> documents) {
        return documents.stream().map(DocumentMassChangeDTO::new).collect(Collectors.toList());
    }

}
