package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.category.Category;
import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.document.file.DocumentFile;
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
@Table(name = "document")
@Data
public class Document implements BaseEntity<Document>, Comparable<Document> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank
    @Column(name = "description", nullable = false)
    private String description;

    @NotBlank
    @Column(name = "revision", nullable = false)
    private String revision;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = true)
    private Category category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = true)
    private Client client;

    @Column(name = "comments", nullable = true)
    private Boolean comments;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private List<DocumentFile> files = new ArrayList<>();

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_By")
    private User updatedBy;

    @Column(name = "updated_At", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "notified_at", nullable = true)
    private LocalDateTime notifiedAt;

    @Deprecated
    protected Document() {
        // Only for JPA
    }

    public Document(String name, String description, String revision,
                    Category category, Client client, Boolean comments, User createdBy) {
        this.name = name;
        this.description = description;
        this.revision = revision;
        this.category = category;
        this.client = client;
        this.comments = comments;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }

    public void update(String name, String description, String revision,
                       Category category, Client client, Boolean comments, User updatedBy) {
        this.name = name;
        this.description = description;
        this.revision = revision;
        this.category = category;
        this.client = client;
        this.comments = comments;
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(Document u) {
        return this.getName().compareTo(u.name);
    }

}
