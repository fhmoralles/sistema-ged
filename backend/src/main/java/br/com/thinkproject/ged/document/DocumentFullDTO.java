package br.com.thinkproject.ged.document;

import br.com.thinkproject.ged.category.CategoryDTO;
import br.com.thinkproject.ged.client.ClientFullDTO;
import br.com.thinkproject.ged.document.file.DocumentFileParams;
import br.com.thinkproject.ged.sysfile.SysFileDTO;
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
    private CategoryDTO category;
    private ClientFullDTO client;
    private Boolean comments;
    private List<SysFileDTO> files = new ArrayList<>();
    private String createdBy;
    private LocalDateTime createdAt;
    private String updateBy;
    private LocalDateTime updatedAt;

    public DocumentFullDTO(Document document) {
        this.id = document.getId();
        this.name = document.getName();
        this.description = document.getDescription();
        this.revision = document.getRevision();
        this.category = new CategoryDTO(document.getCategory());
        this.comments = document.getComments();

        if (!document.getFiles().isEmpty()) {
            files = SysFileDTO.ofEntities(document.getFiles().stream()
                .map(f -> f.getFile()).collect(Collectors.toList()));
        }

        if (document.getClient() != null) {
            this.client = new ClientFullDTO(document.getClient());
        }

        this.createdBy = document.getCreatedBy().getName();
        this.createdAt = document.getCreatedAt();

        if (document.getUpdatedBy() != null) {
            this.updateBy = document.getUpdatedBy().getName();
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
