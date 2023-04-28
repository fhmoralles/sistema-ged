package br.com.qualyvet.ged.news.read;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsReadRepository extends CrudEntityRepository<NewsRead> {

    private static final QNewsRead NEWS_READ = QNewsRead.newsRead;

    NewsReadRepository() {
        super(NewsRead.class, NEWS_READ);
    }

    public List<NewsRead> filterByNews(Long newsId) {
        return listWhere(NEWS_READ.news.id.eq(newsId));
    }

    public NewsRead filterByNewsAndUser(long newsId, long userId) {
        return findOneWhere(NEWS_READ.news.id.eq(newsId), NEWS_READ.user.id.eq(userId));
    }

    public List<NewsRead> filterByUser(Long userId) {
        return listWhere(NEWS_READ.user.id.eq(userId));
    }
}
