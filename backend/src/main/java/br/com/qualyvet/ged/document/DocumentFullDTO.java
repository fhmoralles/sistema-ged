package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.category.CategoryHierarchyBasicDTO;
import br.com.qualyvet.ged.client.ClientFullDTO;
import br.com.qualyvet.ged.document.file.DocumentFileDTO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class DocumentFullDTO {

    public Long id;
    private String name;
    private String description;
    private String revision;
    private CategoryHierarchyBasicDTO category;
    private ClientFullDTO client;
    private Boolean comments;
    private List<DocumentFileDTO> files = new ArrayList<>();
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private Boolean notNotifyUpload;
    private Boolean notNotifySummary;

    public DocumentFullDTO(Document document) {
        this.id = document.getId();
        this.name = document.getName();
        this.description = document.getDescription();
        this.revision = document.getRevision();
        this.category = new CategoryHierarchyBasicDTO(document.getCategory());
        this.comments = document.getComments();
        this.notNotifyUpload = document.getNotNotifyUpload();
        this.notNotifySummary = document.getNotNotifySummary();

        if (!document.getFiles().isEmpty()) {
            files = DocumentFileDTO.ofEntities(document.getFiles());
        }

        if (document.getClient() != null) {
            this.client = new ClientFullDTO(document.getClient());
        }

        this.createdBy = document.getCreatedBy().getName();
        this.createdAt = document.getCreatedAt();

        if (document.getUpdatedBy() != null) {
            this.updatedBy = document.getUpdatedBy().getName();
            this.updatedAt = document.getUpdatedAt();
        }
    }

    public static DocumentFullDTO ofEntity(Document document) {
        return new DocumentFullDTO(document);
    }

    public static List<DocumentFullDTO> ofEntities(List<Document> documents) {
        return documents.stream().map(DocumentFullDTO::new).collect(Collectors.toList());
    }

}
