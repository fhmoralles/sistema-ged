package br.com.qualyvet.ged.news.read;

import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.news.News;
import br.com.qualyvet.ged.news.NewsService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsReadService {

    @Inject
    NewsReadRepository userSubjectRepository;

    @Inject
    UserService userService;

    @Inject
    NewsService newsService;

    public NewsRead findByIdOrThrow(long userSubjectId) {
        return userSubjectRepository.findByIdOptional(userSubjectId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<NewsRead> filterByNews(Long userId) {
        return userSubjectRepository.filterByNews(userId);
    }

    public NewsRead filterByNewsAndUser(Long newsId, Long userId) {
        return userSubjectRepository.filterByNewsAndUser(newsId, userId);
    }

    public NewsRead create(Long newsId, Long userId) {
        NewsRead userSubject = filterByNewsAndUser(newsId, userId);
        User user = userService.findByIdOrThrow(userId);
        News news = newsService.findByIdOrThrow(newsId);

        if (userSubject == null) {
            userSubject = new NewsRead(news, user);
        }

        return userSubjectRepository.persist(userSubject);
    }

    public void delete(long userSubjectId) {
        var userSubject = findByIdOrThrow(userSubjectId);
        userSubjectRepository.delete(userSubject);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByNews(long userId) {
        List<NewsRead> userSubjectList = this.filterByNews(userId);
        for (NewsRead userSubject : userSubjectList) {
            userSubjectRepository.delete(userSubject);
        }
    }

    public void deleteBySubject(long subjectId) {
        List<NewsRead> userSubjectList = this.filterBySubject(subjectId);
        for (NewsRead userSubject : userSubjectList) {
            userSubjectRepository.delete(userSubject);
        }
    }

    public List<NewsReadParams> getParamsByNews(long userId) {
        return this.filterByNews(userId).stream()
                .map(userSubject -> new NewsReadParams(userSubject.getUser()))
                .collect(Collectors.toList());
    }

    public List<NewsRead> filterBySubject(Long userId) {
        return userSubjectRepository.filterByUser(userId);
    }
}
