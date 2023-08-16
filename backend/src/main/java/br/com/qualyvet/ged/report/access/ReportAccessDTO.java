package br.com.qualyvet.ged.report.access;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ReportAccessDTO {

    private String client;
    private String document;
    private String fileName;
    private LocalDateTime createdAt;
    
    private String user;
    private LocalDateTime notifiedAt;
    private LocalDateTime accessedAt;

    public ReportAccessDTO(String client, String document, String fileName, LocalDateTime createdAt, String user,
            LocalDateTime notifiedAt, LocalDateTime accessedAt) {
        super();
        this.client = client;
        this.document = document;
        this.fileName = fileName;
        this.createdAt = createdAt;
        this.user = user;
        this.notifiedAt = notifiedAt;
        this.accessedAt = accessedAt;
    }

    /*
    public static ReportAccessDTO ofEntity(Document document) {
        return new ReportAccessDTO(document);
    }

    public static List<ReportAccessDTO> ofEntities(List<Document> documents) {
        return documents.stream().map(ReportAccessDTO::new).collect(Collectors.toList());
    }
    */
}
