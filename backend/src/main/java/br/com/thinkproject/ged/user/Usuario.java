package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.infra.persistence.converters.StringTrimConverter;
import br.com.thinkproject.ged.infra.persistence.repository.BaseEntity;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Table(name = "\"usuario\"")
@Data
public class Usuario implements BaseEntity<Usuario>, Comparable<Usuario> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "email", nullable = false)
    @Convert(converter = StringTrimConverter.class)
    private String email;

    @Column(name = "senha", nullable = false)
    private String senha;

    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    @Deprecated
    protected Usuario() {
        // Only for JPA
    }

    public Usuario(String email, String senha, Role role) {
        this.email = email;
        this.senha = senha;
        this.role = role;
    }

    public void update(String email, String senha, Role role) {
        this.email = email;
        this.senha = senha;
        this.role = role;
    }

    private String generateHash(String password) {
        return Password.of(password).hash();
    }

    public boolean passwordMatches(String guess) {
        return Password.matches(this.senha, guess);
    }

    public Usuario updateSenha(String senha) {
        this.senha = generateHash(senha);
        return this;
    }

    @Override
    public int compareTo(Usuario u) {
        return this.getEmail().compareTo(u.getEmail());
    }

}
