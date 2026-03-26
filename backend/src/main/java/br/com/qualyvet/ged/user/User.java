package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.infra.persistence.converters.StringTrimConverter;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.category.UserCategory;
import br.com.qualyvet.ged.user.client.UserClient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Entity
@Table(name = "\"user\"")
@Data
@NoArgsConstructor
public class User implements BaseEntity<User>, Comparable<User> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserType type;

    @NotBlank
    @Column(name = "email", nullable = false)
    @Convert(converter = StringTrimConverter.class)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private List<UserClient> clients = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private List<UserCategory> categories = new ArrayList<>();
    
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active;

    @NotNull
    @Column(name = "disallow_download", nullable = false)
    private Boolean disallowDownload;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = true)
    private User createdBy;

    @Column(name = "created_at", nullable = true)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_By")
    private User updatedBy;

    @Column(name = "updated_At", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "last_login", nullable = true)
    private LocalDateTime lastLogin;

    public User(String name, UserType type, String email, String password, User createdBy, Boolean active,
        Boolean disallowDownload) {
        this.name = name;
        this.type = type;
        this.email = email;
        this.password = generateHash(password);
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.active = active;
        this.disallowDownload = disallowDownload;
    }

    public void update(String name, UserType type, String email, String password, User updatedBy, Boolean active,
        Boolean disallowDownload) {
        this.name = name;
        this.email = email;
        if (StringUtils.isNotBlank(password)) {
            this.password = generateHash(password);
        }
        this.type = type;
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
        this.active = active;
        this.disallowDownload = disallowDownload;
    }

    public void updateProfile(String name, String email, String password, User updatedBy) {
        this.name = name;
        this.email = email;
        if (StringUtils.isNotBlank(password)) {
            this.password = generateHash(password);
        }
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    private String generateHash(String password) {
        return Password.of(password).hash();
    }

    public boolean passwordMatches(String guess) {
        return Password.matches(this.password, guess);
    }

    public User updateSenha(String password) {
        this.password = generateHash(password);
        return this;
    }

    @Override
    public int compareTo(User u) {
        return this.getEmail().compareTo(u.getEmail());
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
        User other = (User) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
