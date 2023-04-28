package br.com.qualyvet.ged.news.subject;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.news.News;
import br.com.qualyvet.ged.subject.Subject;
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
@Table(name = "news_subject")
@Data
public class NewsSubject implements BaseEntity<NewsSubject> {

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
    @JoinColumn(name = "subject_id", nullable = false, updatable = false)
    private Subject subject;

    public NewsSubject() {
    }

    public NewsSubject(News news, Subject subject) {
        this.news = news;
        this.subject = subject;
    }

    public NewsSubject update(Subject subject) {
        this.subject = subject;
        return this;
    }

}
