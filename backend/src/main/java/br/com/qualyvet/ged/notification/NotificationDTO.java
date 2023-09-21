package br.com.qualyvet.ged.notification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class NotificationDTO {

    public Long id;
    private String title;

    private String content;

    private NotificationType notificationType;

    private LocalDateTime notificationDate;

    public NotificationDTO(Notification notification) {
        this.id = notification.getId();
        this.title = notification.getTitle();
        this.content = notification.getContent();
        this.notificationType = notification.getNotificationType();
        this.notificationDate = notification.getNotificationDate();
    }

    public static NotificationDTO ofEntity(Notification notification) {
        return new NotificationDTO(notification);
    }

    public static List<NotificationDTO> ofEntities(List<Notification> newsses) {
        return newsses.stream().map(NotificationDTO::new).collect(Collectors.toList());
    }

}
