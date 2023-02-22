package br.com.thinkproject.ged.user.client;

import br.com.thinkproject.ged.client.Client;
import br.com.thinkproject.ged.infra.persistence.repository.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "user_client")
@Data
public class UserClient implements BaseEntity<UserClient> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false, updatable = false)
    private Client client;

    public UserClient() {
    }

    public UserClient(Long userId, Client client) {
        this.userId = userId;
        this.client = client;
    }

    public UserClient update(Client client) {
        this.client = client;
        return this;
    }

}
