package br.com.thinkproject.ged.user.client;

import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserClientRepository extends CrudEntityRepository<UserClient> {

    private static final QUserClient USER_CLIENT = QUserClient.userClient;

    UserClientRepository() {
        super(UserClient.class, USER_CLIENT);
    }

    public List<UserClient> filterByUser(Long userId) {
        return listWhere(USER_CLIENT.userId.eq(userId));
    }

    public UserClient filterByUserAndClient(long userId, long clientId) {
        return findOneWhere(USER_CLIENT.userId.eq(userId), USER_CLIENT.client.id.eq(clientId));
    }

    public List<UserClient> filterByClient(Long clientId) {
        return listWhere(USER_CLIENT.client.id.eq(clientId));
    }
}
