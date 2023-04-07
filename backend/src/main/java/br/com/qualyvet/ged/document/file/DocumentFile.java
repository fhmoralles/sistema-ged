package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.document.file.clicked.DocumentFileClicked;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotified;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.sysfile.SysFile;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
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
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "document_id", nullable = false, updatable = false)
    private Document document;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "file_id", nullable = false, updatable = false)
    private SysFile file;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "notified_at", nullable = true)
    private LocalDateTime notifiedAt;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "documentFile")
    //@JoinColumn(name = "document_file_id")
    private List<DocumentFileNotified> notifiedList = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "documentFile")
    //@JoinColumn(name = "document_file_id")
    private List<DocumentFileClicked> clicksList = new ArrayList<>();

    public DocumentFile() {
    }

    public DocumentFile(Document document, SysFile file) {
        this.document = document;
        this.file = file;
        this.uploadedAt = LocalDateTime.now();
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
