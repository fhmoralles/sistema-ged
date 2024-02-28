package br.com.qualyvet.ged.notification;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.transaction.Transactional.TxType;

@ApplicationScoped
@Transactional
public class NotificationService {

    @Inject
    NotificationRepository notificationRepository;

    @Inject
    UserService userService;

    @Inject
    @CurrentUser
    User user;

    public Notification findByIdOrThrow(long newsId) {
        return notificationRepository.findByIdOptional(newsId)
            .orElseThrow(() -> new BusinessException("Notificação não encontrado"));
    }

    public List<Notification> filter() {
        return notificationRepository.filter(new NotificationFilter(this.user.getId()));
    }

    public Notification create(NotificationParams params) {

        User user = userService.findByIdOrThrow(params.getUserId());

        Notification notification = new Notification(
            params.getTitle(),
            params.getContent(),
            params.getNotificationType(),
            user
        );

        notification = notificationRepository.persist(notification);
        return notification;
    }

    @Transactional(value = TxType.REQUIRES_NEW)
    public void createFromScheduler(NotificationParams params) {
        this.create(params);
    }
    
    public Notification persist(Notification notification) {
        return notificationRepository.persist(notification);
    }

    public void markAsRead(Long notifcationId) {

        Notification notification = notificationRepository.findById(notifcationId);
        notification.setReadConfirmation(true);

        notificationRepository.persist(notification);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long newsId) {
        Notification notification = findByIdOrThrow(newsId);
        notificationRepository.delete(notification);
    }

}
