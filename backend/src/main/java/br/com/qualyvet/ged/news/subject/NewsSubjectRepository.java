package br.com.qualyvet.ged.news.subject;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsSubjectRepository extends CrudEntityRepository<NewsSubject> {

    private static final QNewsSubject NEWS_SUBJECT = QNewsSubject.newsSubject;

    NewsSubjectRepository() {
        super(NewsSubject.class, NEWS_SUBJECT);
    }

    public List<NewsSubject> filterByNews(Long newsId) {
        return listWhere(NEWS_SUBJECT.news.id.eq(newsId));
    }

    public NewsSubject filterByNewsAndSubject(long newsId, long subjectId) {
        return findOneWhere(NEWS_SUBJECT.news.id.eq(newsId), NEWS_SUBJECT.subject.id.eq(subjectId));
    }

    public List<NewsSubject> filterBySubject(Long subjectId) {
        return listWhere(NEWS_SUBJECT.subject.id.eq(subjectId));
    }
}
