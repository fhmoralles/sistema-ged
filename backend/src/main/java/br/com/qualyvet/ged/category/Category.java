package br.com.qualyvet.ged.category;

import br.com.qualyvet.ged.document.Document;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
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
@Table(name = "category")
@Data
public class Category implements BaseEntity<Category>, Comparable<Category> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoryType type;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_hierarchy", nullable = true)
    private Category categoryHierarchy;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "categoryHierarchy")
    //@JoinColumn(name = "category_hierarchy")
    private List<Category> categoriesChilds = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "category")
    //@JoinColumn(name = "category_id")
    private List<Document> documents = new ArrayList<>();

    @Deprecated
    protected Category() {
        // Only for JPA
    }

    public Category(String name, CategoryType type, Category categoryHierarchy) {
        this.name = name;
        this.type = type;
        this.categoryHierarchy = categoryHierarchy;
    }

    public void update(String name, Category categoryHierarchy) {
        this.name = name;
        this.categoryHierarchy = categoryHierarchy;
    }

    @Override
    public int compareTo(Category o) {
        return this.name.compareTo(o.getName());
    }
}
