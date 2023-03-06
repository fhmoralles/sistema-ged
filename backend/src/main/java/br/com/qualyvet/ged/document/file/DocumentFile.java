package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.sysfile.SysFile;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "document_file")
@Data
public class DocumentFile implements BaseEntity<DocumentFile>, Comparable<DocumentFile> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "document_id", nullable = false, updatable = false)
    private Long documentId;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "file_id", nullable = false, updatable = false)
    private SysFile file;

    @Column(name = "uploaded_at", nullable = true)
    private LocalDateTime uploadedAt;

    public DocumentFile() {
    }

    public DocumentFile(Long documentId, SysFile file) {
        this.documentId = documentId;
        this.file = file;
    }

    public DocumentFile update(SysFile file) {
        this.file = file;
        return this;
    }

    @Override
    public int compareTo(DocumentFile o) {
        return this.id.compareTo(o.getId());
    }
}
