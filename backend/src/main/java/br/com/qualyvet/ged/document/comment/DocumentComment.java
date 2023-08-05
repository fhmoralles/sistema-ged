package br.com.qualyvet.ged.document.comment;

import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.User;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "comment_answered_id")
    private DocumentComment commentAnswered;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "commentAnswered")
    private List<DocumentComment> answersList = new ArrayList<>();

    @Deprecated
    protected DocumentComment() {
        // Only for JPA
    }

    public DocumentComment(String comment, Document document, DocumentComment commentAnswered, User createdBy) {
        this.comment = comment;
        this.document = document;
        this.commentAnswered = commentAnswered;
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
