package br.com.qualyvet.ged.client;

import br.com.qualyvet.ged.client.subject.ClientSubject;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.client.UserClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "client")
@Getter
@Setter
@NoArgsConstructor
public class Client implements BaseEntity<Client>, Comparable<Client> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "social_name", nullable = false)
    private String socialName;

    @NotBlank
    @Column(name = "trade_name", nullable = false)
    private String tradeName;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ClientType clientType;

    @NotBlank
    @Column(name = "cnpj_cpf", nullable = false)
    private String cnpjCpf;

    @Column(name = "inspection_info", nullable = false)
    private String inspectionInfo;

    @Column(name = "cep", nullable = true)
    private String cep;

    @Column(name = "address", nullable = true)
    private String address;

    @Column(name = "number", nullable = true)
    private String number;

    @Column(name = "neighborhood", nullable = true)
    private String neighborhood;

    @Column(name = "city", nullable = true)
    private String city;

    @Column(name = "state", nullable = true)
    private String state;

    @Column(name = "complement", nullable = true)
    private String complement;

    @Column(name = "phone", nullable = true)
    private String phone;

    @Column(name = "cellphone", nullable = true)
    private String cellphone;

    @Column(name = "image", nullable = true)
    private String image;

    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private List<UserClient> users = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private List<ClientSubject> subjects = new ArrayList<>();
    
    public Client(String socialName, String tradeName, ClientType clientType, String cnpjCpf,
                  String inspectionInfo, String cep, String address, String number,
                  String neighborhood, String city, String state, String complement,
                  String phone, String cellphone, Boolean active) {
        this.socialName = socialName;
        this.tradeName = tradeName;
        this.clientType = clientType;
        this.cnpjCpf = cnpjCpf;
        this.inspectionInfo = inspectionInfo;
        this.cep = cep;
        this.address = address;
        this.number = number;
        this.neighborhood = neighborhood;
        this.city = city;
        this.state = state;
        this.complement = complement;
        this.phone = phone;
        this.cellphone = cellphone;
        this.active = active;
    }

    public void update(String socialName, String tradeName, ClientType clientType, String cnpjCpf,
                       String inspectionInfo, String cep, String address, String number,
                       String neighborhood, String city, String state, String complement,
                       String phone, String cellphone, Boolean active) {
        this.socialName = socialName;
        this.tradeName = tradeName;
        this.clientType = clientType;
        this.cnpjCpf = cnpjCpf;
        this.inspectionInfo = inspectionInfo;
        this.cep = cep;
        this.address = address;
        this.number = number;
        this.neighborhood = neighborhood;
        this.city = city;
        this.state = state;
        this.complement = complement;
        this.phone = phone;
        this.cellphone = cellphone;
        this.active = active;
    }

    @Override
    public int compareTo(Client o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Client other = (Client) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
