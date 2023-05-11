package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.subject.ClientSubject;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.storage.StorageService;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.news.client.NewsClientService;
import br.com.qualyvet.ged.news.read.NewsRead;
import br.com.qualyvet.ged.news.read.NewsReadService;
import br.com.qualyvet.ged.news.subject.NewsSubjectService;
import br.com.qualyvet.ged.subject.Subject;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import br.com.qualyvet.ged.user.UserType;
import br.com.qualyvet.ged.user.client.UserClient;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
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
    NewsSubjectService newsSubjectService;
    
    @Inject
    NewsReadService newsReadService;
    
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

    public List<News> listDashboard() {
        
        List<News> newss = new ArrayList<>();
        if (user.getType() == UserType.ADMIN) {
            newss = newsRepository.filterClientsOrSubjects(null, null);
        } else {
            // List<Long> subjects, List<Long> clients
            User newsLogged = userService.findByIdOrThrow(this.user.getId());

            //List<Long> subjects =
            List<Client> clients = newsLogged.getClients().stream().map(UserClient::getClient)
                    .collect(Collectors.toList());
            List<Long> idsClients = clients.stream().map(Client::getId).collect(Collectors.toList());

            //
            List<Subject> subjects = new ArrayList<>();
            clients.forEach(client -> 
                subjects.addAll(client.getSubjects().stream().map(ClientSubject::getSubject)
                        .collect(Collectors.toList())));
            List<Long> idsSubjects = subjects.stream().map(Subject::getId).collect(Collectors.toList());
            
            //
            newss = newsRepository.filterClientsOrSubjects(idsSubjects, idsClients);
        }
        
        // Filtar por não lido.
        Iterator<News> ite = newss.iterator();
        while (ite.hasNext()) {
            News news = ite.next();
            List<User> usersRead = news.getReads().stream().map(NewsRead::getUser).collect(Collectors.toList());
            List<Long> idsUserRead = usersRead.stream().map(User::getId).collect(Collectors.toList());
            if (idsUserRead.contains(this.user.getId())) {
                ite.remove();
            }
        }
        
        return newss;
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
            params.getBackgroundColor(),
            newsLogged
        );

        if (params.getImageFile() != null) {
            news.setImage(storageService
                .createImageFile(params.getImageFile()));
        }
        
        news = newsRepository.persist(news);
        extractedUpdateClientReferences(params, news);
        extractedUpdateSubjectReferences(params, news);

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
            params.getBackgroundColor(),
            newsLogged
        );
        extractedUpdateClientReferences(params, news);
        extractedUpdateSubjectReferences(params, news);

        if (params.getImageFile() != null) {
            news.setImage(storageService
                .createImageFile(params.getImageFile()));
        }
        
        return newsRepository.merge(news);
    }

    private void extractedUpdateClientReferences(NewsParams params, News news) {

        newsClientService.deleteByNews(news.getId());
        if (params.getClients() != null) {
            params.getClients().forEach(customerId -> newsClientService.create(news.getId(), customerId));
        }
    }

    private void extractedUpdateSubjectReferences(NewsParams params, News news) {

        newsSubjectService.deleteByNews(news.getId());
        if (params.getSubjects() != null) {
            params.getSubjects().forEach(subjectId -> newsSubjectService.create(news.getId(), subjectId));
        }
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long newsId) {
        newsClientService.deleteByNews(newsId);

        News news = findByIdOrThrow(newsId);
        newsRepository.delete(news);
    }
    
    public void markAsRead(Long newsId) {
        newsReadService.create(newsId, this.user.getId());
    }

}
