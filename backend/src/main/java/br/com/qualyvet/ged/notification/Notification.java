package br.com.qualyvet.ged.notification;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.User;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notification")
@Data
@NoArgsConstructor
public class Notification implements BaseEntity<Notification>, Comparable<Notification> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "title", nullable = false)
    private String title;

    @NotBlank
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "read_confirmation", nullable = false)
    private Boolean readConfirmation;

    @Column(name = "notification_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    @Column(name = "notification_date", nullable = true)
    private LocalDateTime notificationDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(name = "accession_id", nullable = false)
    private Long acessionId;

    @Column(name = "scheduling_id", nullable = false)
    private Long schedulingId;

    public Notification(String title, String content,
                        NotificationType notificationType, User user) {
        this.title = title;
        this.content = content;
        this.notificationType = notificationType;
        this.notificationDate = LocalDateTime.now();
        this.user = user;
        this.readConfirmation = false;
    }

    public void update(String title, String content, Boolean readConfirmation,
                       NotificationType notificationType, LocalDateTime notificationDate, User user) {
        this.title = title;
        this.content = content;
        this.readConfirmation = readConfirmation;
        this.notificationType = notificationType;
        this.notificationDate = notificationDate;
        this.user = user;
    }

    @Override
    public int compareTo(Notification o) {
        // TODO Auto-generated method stub
        return 0;
    }

}
