package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.Optional;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UsuarioRepository extends CrudEntityRepository<Usuario> {

    private static final QUsuario USUARIO = QUsuario.usuario;

    UsuarioRepository() {
        super(Usuario.class, USUARIO);
    }

    public Optional<Usuario> findByEmail(String email) {
        return findOneOptionalWhere(USUARIO.email.eq(email));
    }

    public boolean existsUserWithEmail(Usuario usuario, String email) {
        return existsWhere(USUARIO.email.equalsIgnoreCase(email),
            Queries.optional(USUARIO.id::ne, usuario.getId()));
    }
}
