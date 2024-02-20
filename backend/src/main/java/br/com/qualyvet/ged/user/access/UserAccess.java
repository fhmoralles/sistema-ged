package br.com.qualyvet.ged.user.access;

import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_access")
@Data
@NoArgsConstructor
public class UserAccess implements BaseEntity<UserAccess> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = true)
    private Long userId;

    @Column(name = "client_id", nullable = true)
    private Long clientId;

    @Column(name = "access_at", nullable = false)
    private LocalDateTime accessAt;

    public UserAccess(Long userId, Long clientId) {
        this.userId = userId;
        this.clientId = clientId;
        this.accessAt = LocalDateTime.now();
    }

}
