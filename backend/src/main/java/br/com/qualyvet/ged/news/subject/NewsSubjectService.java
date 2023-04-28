package br.com.qualyvet.ged.news.subject;

import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.news.News;
import br.com.qualyvet.ged.news.NewsService;
import br.com.qualyvet.ged.subject.Subject;
import br.com.qualyvet.ged.subject.SubjectService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsSubjectService {

    @Inject
    NewsSubjectRepository newsSubjectRepository;

    @Inject
    SubjectService subjectService;

    @Inject
    NewsService newsService;

    public NewsSubject findByIdOrThrow(long newsSubjectId) {
        return newsSubjectRepository.findByIdOptional(newsSubjectId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<NewsSubject> filterByNews(Long newsId) {
        return newsSubjectRepository.filterByNews(newsId);
    }

    public NewsSubject filterByNewsAndSubject(Long newsId, Long subjectId) {
        return newsSubjectRepository.filterByNewsAndSubject(newsId, subjectId);
    }

    public NewsSubject create(Long newsId, Long subjectId) {
        NewsSubject newsSubject = filterByNewsAndSubject(newsId, subjectId);
        Subject subject = subjectService.findByIdOrThrow(subjectId);
        News news = newsService.findByIdOrThrow(newsId);

        if (newsSubject == null) {
            newsSubject = new NewsSubject(news, subject);
        }

        return newsSubjectRepository.persist(newsSubject);
    }

    public void delete(long newsSubjectId) {
        var newsSubject = findByIdOrThrow(newsSubjectId);
        newsSubjectRepository.delete(newsSubject);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByNews(long newsId) {
        List<NewsSubject> newsSubjectList = this.filterByNews(newsId);
        for (NewsSubject newsSubject : newsSubjectList) {
            newsSubjectRepository.delete(newsSubject);
        }
    }

    public void deleteBySubject(long subjectId) {
        List<NewsSubject> newsSubjectList = this.filterBySubject(subjectId);
        for (NewsSubject newsSubject : newsSubjectList) {
            newsSubjectRepository.delete(newsSubject);
        }
    }

    public List<NewsSubjectParams> getParamsByNews(long newsId) {
        return this.filterByNews(newsId).stream()
                .map(newsSubject -> new NewsSubjectParams(newsSubject.getSubject()))
                .collect(Collectors.toList());
    }

    public List<NewsSubject> filterBySubject(Long subjectId) {
        return newsSubjectRepository.filterBySubject(subjectId);
    }
}
