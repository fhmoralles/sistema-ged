package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsRepository extends CrudEntityRepository<News> {

    private static final QNews NEWS = QNews.news;

    NewsRepository() {
        super(News.class, NEWS);
    }

    public List<News> filter(NewsFilter filters) {
        return searchQuery(filters.getSearch(), NEWS.title, NEWS.description)
            .where(Queries.optional(NEWS.clients.any().client.id::in, filters.getClientId()))
            .orderBy(NEWS.id.asc())
            .fetch();
    }

    public List<News> filterClientsOrSubjects(List<Long> subjects, List<Long> clients) {
        return entityQuery()
            .where(clients != null ? Queries.optional(NEWS.clients.any().client.id::in, clients)
                .or(subjects != null ? Queries.optional(NEWS.subjects.any().subject.id::in, subjects)
                    : null).or(NEWS.clients.isEmpty().and(NEWS.subjects.isEmpty())) : null)
            .orderBy(NEWS.id.asc())
            .fetch();
    }

    public PaginationDTO<NewsDTO> filterPagination(NewsFilter filters) {

        JPAQuery query = searchQuery(filters.getSearch(), NEWS.title)
            .orderBy(NEWS.id.asc())
            .limit(filters.getPageSize())
            .offset((filters.getPageIndex() - 1) * filters.getPageSize());

        long total = query.fetchCount();
        List<News> users = query.fetch();
        List<NewsDTO> userDTOs = NewsDTO.ofEntities(users);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, userDTOs);
    }

    public List<News> filterByClient(long clientId) {
        return listWhere(NEWS.clients.any().client.id.in(clientId));
    }

}
