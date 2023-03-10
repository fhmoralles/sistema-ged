package br.com.qualyvet.ged.document.file.notified;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "document_file_notified")
@Data
public class DocumentFileNotified implements BaseEntity<DocumentFileNotified>, Comparable<DocumentFileNotified> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "document_file_id", nullable = false, updatable = false)
    private Long documentFileId;

    @NotNull
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "notified_at", nullable = true)
    private LocalDateTime notifiedAt;

    public DocumentFileNotified() {
    }

    public DocumentFileNotified(Long documentFileId, Long userId) {
        this.documentFileId = documentFileId;
        this.userId = userId;
        this.notifiedAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(DocumentFileNotified o) {
        return this.id.compareTo(o.id);
    }
}
