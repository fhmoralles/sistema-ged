package br.com.qualyvet.ged.news.client;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsClientRepository extends CrudEntityRepository<NewsClient> {

    private static final QNewsClient NEWS_CLIENT = QNewsClient.newsClient;

    NewsClientRepository() {
        super(NewsClient.class, NEWS_CLIENT);
    }

    public List<NewsClient> filterByNews(Long newsId) {
        return listWhere(NEWS_CLIENT.news.id.eq(newsId));
    }

    public NewsClient filterByNewsAndClient(long newsId, long clientId) {
        return findOneWhere(NEWS_CLIENT.news.id.eq(newsId), NEWS_CLIENT.client.id.eq(clientId));
    }

    public List<NewsClient> filterByClient(Long clientId) {
        return listWhere(NEWS_CLIENT.client.id.eq(clientId));
    }
}
