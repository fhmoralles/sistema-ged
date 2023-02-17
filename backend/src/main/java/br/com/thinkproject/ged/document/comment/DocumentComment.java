package br.com.thinkproject.ged.document.comment;

import br.com.thinkproject.ged.document.Document;
import br.com.thinkproject.ged.infra.persistence.repository.BaseEntity;
import br.com.thinkproject.ged.user.User;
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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "document_comment")
@Data
public class DocumentComment implements BaseEntity<DocumentComment>, Comparable<DocumentComment> {

    private static final int I_UM_NEG = -1;
    private static final int I_UM_POS = 1;
    private static final int I_ZERO_POS = 0;

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "comment", nullable = false)
    private String comment;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Deprecated
    protected DocumentComment() {
        // Only for JPA
    }

    public DocumentComment(String comment, Document document, User createdBy) {
        this.comment = comment;
        this.document = document;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }

    public void update(String comment) {
        this.comment = comment;
    }

    @Override
    public int compareTo(DocumentComment o) {
        if (this.getCreatedAt().isBefore(o.getCreatedAt())) {
            return I_UM_NEG;
        } else if (this.getCreatedAt().isAfter(o.getCreatedAt())) {
            return I_UM_POS;
        }
        return I_ZERO_POS;
    }
}
