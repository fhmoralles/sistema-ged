package br.com.qualyvet.ged.news.client;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.news.News;
import br.com.qualyvet.ged.news.NewsService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NewsClientService {

    @Inject
    NewsClientRepository userClientRepository;

    @Inject
    ClientService clientService;

    @Inject
    NewsService userService;

    public NewsClient findByIdOrThrow(long userClientId) {
        return userClientRepository.findByIdOptional(userClientId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<NewsClient> filterByNews(Long userId) {
        return userClientRepository.filterByNews(userId);
    }

    public NewsClient filterByNewsAndClient(Long userId, Long clientId) {
        return userClientRepository.filterByNewsAndClient(userId, clientId);
    }

    public NewsClient create(Long userId, Long clientId) {
        NewsClient userClient = filterByNewsAndClient(userId, clientId);
        Client client = clientService.findByIdOrThrow(clientId);
        News user = userService.findByIdOrThrow(userId);

        if (userClient == null) {
            userClient = new NewsClient(user, client);
        }

        return userClientRepository.persist(userClient);
    }

    public void delete(long userClientId) {
        var userClient = findByIdOrThrow(userClientId);
        userClientRepository.delete(userClient);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByNews(long userId) {
        List<NewsClient> userClientList = this.filterByNews(userId);
        for (NewsClient userClient : userClientList) {
            userClientRepository.delete(userClient);
        }
    }

    public void deleteByClient(long clientId) {
        List<NewsClient> userClientList = this.filterByClient(clientId);
        for (NewsClient userClient : userClientList) {
            userClientRepository.delete(userClient);
        }
    }

    public List<NewsClientParams> getParamsByNews(long userId) {
        return this.filterByNews(userId).stream()
                .map(userClient -> new NewsClientParams(userClient.getClient()))
                .collect(Collectors.toList());
    }

    public List<NewsClient> filterByClient(Long clientId) {
        return userClientRepository.filterByClient(clientId);
    }
}
