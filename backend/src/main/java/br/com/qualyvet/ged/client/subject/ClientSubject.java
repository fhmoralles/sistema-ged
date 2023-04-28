package br.com.qualyvet.ged.client.subject;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.subject.Subject;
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
@Table(name = "client_subject")
@Data
public class ClientSubject implements BaseEntity<ClientSubject> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false, updatable = false)
    private Client client;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false, updatable = false)
    private Subject subject;

    public ClientSubject() {
    }

    public ClientSubject(Client client, Subject subject) {
        this.client = client;
        this.subject = subject;
    }

    public ClientSubject update(Subject subject) {
        this.subject = subject;
        return this;
    }

}
