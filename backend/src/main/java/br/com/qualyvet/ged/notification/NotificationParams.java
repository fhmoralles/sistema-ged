package br.com.qualyvet.ged.notification;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NotificationParams {

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private NotificationType notificationType;

    private Long userId;

    public NotificationParams(String title, String content,
                              NotificationType notificationType, Long userId) {
        this.title = title;
        this.content = content;
        this.notificationType = notificationType;
        this.userId = userId;
    }
}
