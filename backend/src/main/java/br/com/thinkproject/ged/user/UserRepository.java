package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.thinkproject.ged.infra.util.PaginationDTO;
import br.com.thinkproject.ged.user.client.UserClient;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.List;
import java.util.Optional;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserRepository extends CrudEntityRepository<User> {

    private static final QUser USER = QUser.user;

    UserRepository() {
        super(User.class, USER);
    }

    public List<User> filter(UserFilter filters) {
        return searchQuery(filters.getSearch(), USER.name, USER.email)
            .orderBy(USER.id.asc())
            .fetch();
    }

    public PaginationDTO<UserBasicDTO> filterPagination(UserFilter filters) {

        JPAQuery query = searchQuery(filters.getSearch(), USER.name,
            USER.email).orderBy(USER.id.asc());

        long total = query.fetchCount();
        List<User> users = query.fetch();
        List<UserBasicDTO> userDTOs = UserBasicDTO.ofEntities(users);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, userDTOs);
    }

    public Optional<User> findByEmail(String email) {
        return findOneOptionalWhere(USER.email.eq(email));
    }

    public boolean existsUserWithEmail(User user, String email) {
        return existsWhere(USER.email.equalsIgnoreCase(email),
            Queries.optional(USER.id::ne, user.getId()));
    }

//    public List<User> filterByUser(Long userId) {
//        return listWhere(USER_CLIENT.userId.eq(userId));
//    }
}
