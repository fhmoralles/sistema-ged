package br.com.qualyvet.ged.document.file.clicked;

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
@Table(name = "document_file_clicked")
@Data
public class DocumentFileClicked implements BaseEntity<DocumentFileClicked>, Comparable<DocumentFileClicked> {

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

    @Column(name = "clicked_at", nullable = true)
    private LocalDateTime clickedAt;

    public DocumentFileClicked() {
    }

    public DocumentFileClicked(Long documentFileId, Long userId) {
        this.documentFileId = documentFileId;
        this.userId = userId;
        this.clickedAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(DocumentFileClicked o) {
        return this.id.compareTo(o.id);
    }
}
