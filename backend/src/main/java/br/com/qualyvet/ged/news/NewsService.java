package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.storage.StorageService;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.news.client.NewsClientService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsService {

    @Inject
    NewsRepository newsRepository;

    @Inject
    NewsClientService newsClientService;

    @Inject
    UserService userService;
    
    @Inject
    @CurrentUser
    User user;
    
    @Inject
    StorageService storageService;
    
    public News findByIdOrThrow(long newsId) {
        return newsRepository.findByIdOptional(newsId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public List<News> filter(NewsFilter filters) {
        return newsRepository.filter(filters);
    }

    public List<News> filterByClient(Long clientId) {
        return newsRepository.filterByClient(clientId);
    }

    public PaginationDTO<NewsDTO> filterPagination(NewsFilter filters) {
        return newsRepository.filterPagination(filters);
    }

    public News create(NewsParams params) {

        User newsLogged = userService.findByIdOrThrow(this.user.getId());

        News news = new News(
            params.getTitle(),
            params.getDescription(),
            params.getImage(),
            newsLogged
        );

        if (params.getImageFile() != null) {
            news.setImage(storageService
                .createImageFile(params.getImageFile()));
        }
        
        news = newsRepository.persist(news);
        extractedUpdateReferences(params, news);

        return news;
    }

    public News persist(News news) {
        return newsRepository.persist(news);
    }

    public News update(long newsId, NewsParams params) {

        News news = findByIdOrThrow(newsId);
        User newsLogged = userService.findByIdOrThrow(this.user.getId());

        news.update(
            params.getTitle(),
            params.getDescription(),
            params.getImage(),
            newsLogged
        );
        extractedUpdateReferences(params, news);

        if (params.getImageFile() != null) {
            news.setImage(storageService
                .createImageFile(params.getImageFile()));
        }
        
        return newsRepository.merge(news);
    }

    private void extractedUpdateReferences(NewsParams params, News news) {

        newsClientService.deleteByNews(news.getId());
        if (params.getClients() != null) {
            params.getClients().forEach(customerId -> newsClientService.create(news.getId(), customerId));
        }
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long newsId) {
        newsClientService.deleteByNews(newsId);

        News news = findByIdOrThrow(newsId);
        newsRepository.delete(news);
    }
}
