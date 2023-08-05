package br.com.qualyvet.ged.news.read;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.news.News;
import br.com.qualyvet.ged.user.User;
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
@Table(name = "news_read")
@Data
public class NewsRead implements BaseEntity<NewsRead> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "news_id", nullable = false, updatable = false)
    private News news;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    public NewsRead() {
    }

    public NewsRead(News news, User user) {
        this.news = news;
        this.user = user;
    }

    public NewsRead update(User user) {
        this.user = user;
        return this;
    }

}
