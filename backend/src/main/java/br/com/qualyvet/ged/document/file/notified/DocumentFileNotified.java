package br.com.qualyvet.ged.document.file.notified;

import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.User;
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
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "document_file_notified")
@Getter
@NoArgsConstructor
public class DocumentFileNotified implements BaseEntity<DocumentFileNotified>, Comparable<DocumentFileNotified> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "document_file_id", nullable = false, updatable = false)
    private DocumentFile documentFile;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "notified_at", nullable = true)
    private LocalDateTime notifiedAt;

    public DocumentFileNotified(DocumentFile documentFile, User user) {
        this.documentFile = documentFile;
        this.user = user;
        this.notifiedAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(DocumentFileNotified o) {
        return this.id.compareTo(o.id);
    }
}
