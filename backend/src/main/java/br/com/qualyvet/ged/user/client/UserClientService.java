package br.com.qualyvet.ged.user.client;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserClientService {

    @Inject
    UserClientRepository userClientRepository;

    @Inject
    ClientService clientService;

    @Inject
    UserService userService;

    public UserClient findByIdOrThrow(long userClientId) {
        return userClientRepository.findByIdOptional(userClientId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<UserClient> filterByUser(Long userId) {
        return userClientRepository.filterByUser(userId);
    }

    public UserClient filterByUserAndClient(Long userId, Long clientId) {
        return userClientRepository.filterByUserAndClient(userId, clientId);
    }

    public UserClient create(Long userId, Long clientId) {
        UserClient userClient = filterByUserAndClient(userId, clientId);
        Client client = clientService.findByIdOrThrow(clientId);
        User user = userService.findByIdOrThrow(userId);

        if (userClient == null) {
            userClient = new UserClient(user, client);
        }

        return userClientRepository.persist(userClient);
    }

    public void delete(long userClientId) {
        var userClient = findByIdOrThrow(userClientId);
        userClientRepository.delete(userClient);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByUser(long userId) {
        List<UserClient> userClientList = this.filterByUser(userId);
        for (UserClient userClient : userClientList) {
            userClientRepository.delete(userClient);
        }
    }

    public void deleteByClient(long clientId) {
        List<UserClient> userClientList = this.filterByClient(clientId);
        for (UserClient userClient : userClientList) {
            userClientRepository.delete(userClient);
        }
    }

    public List<UserClientParams> getParamsByUser(long userId) {
        return this.filterByUser(userId).stream()
                .map(userClient -> new UserClientParams(userClient.getClient()))
                .collect(Collectors.toList());
    }

    public List<UserClient> filterByClient(Long clientId) {
        return userClientRepository.filterByClient(clientId);
    }
}
