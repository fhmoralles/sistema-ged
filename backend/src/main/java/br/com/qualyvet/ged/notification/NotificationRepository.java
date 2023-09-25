package br.com.qualyvet.ged.notification;

import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class NotificationRepository extends CrudEntityRepository<Notification> {

    private static final QNotification NOTIFICATION = QNotification.notification;

    NotificationRepository() {
        super(Notification.class, NOTIFICATION);
    }

    public List<Notification> filter(NotificationFilter filters) {
        return entityQuery()
            .where(Queries.optional(NOTIFICATION.user.id::eq, filters.getUserId()))
            .where(NOTIFICATION.readConfirmation.isFalse())
            .orderBy(NOTIFICATION.id.asc())
            .fetch();
    }

}
