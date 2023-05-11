package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.news.client.NewsClient;
import br.com.qualyvet.ged.news.read.NewsRead;
import br.com.qualyvet.ged.news.subject.NewsSubject;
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
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "news")
@Data
@NoArgsConstructor
public class News implements BaseEntity<News>, Comparable<News> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "title", nullable = false)
    private String title;

    @NotBlank
    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "image", nullable = false)
    private String image;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = true)
    private User createdBy;

    @Column(name = "created_at", nullable = true)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_by", nullable = true)
    private User updatedBy;

    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "background_color", nullable = false)
    private String backgroundColor;
    
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private List<NewsClient> clients = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private List<NewsSubject> subjects = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private List<NewsRead> reads = new ArrayList<>();
    
    public News(String title, String description, String image, String backgroundColor, User createdBy) {
        this.title = title;
        this.description = description;
        this.image = image;
        this.backgroundColor  = backgroundColor;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.updatedBy = createdBy;
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description, String image, String backgroundColor, User updatedBy) {
        this.title = title;
        this.description = description;
        this.image = image;
        this.backgroundColor  = backgroundColor;
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(News o) {
        // TODO Auto-generated method stub
        return 0;
    }

}
