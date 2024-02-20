package br.com.qualyvet.ged.user.access;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserAccessRepository extends CrudEntityRepository<UserAccess> {

    private static final QUserAccess USER_ACCESS = QUserAccess.userAccess;

    UserAccessRepository() {
        super(UserAccess.class, USER_ACCESS);
    }

}
