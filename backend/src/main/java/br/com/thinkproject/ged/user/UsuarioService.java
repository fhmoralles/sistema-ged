package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.auth.CurrentUser;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import java.util.Optional;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    @CurrentUser
    Usuario usuario;

    public Usuario findByIdOrThrow(long usuarioId) {
        return usuarioRepository.findByIdOptional(usuarioId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario findByEmailOrThrow(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public Usuario create(UsuarioParams params) {

        Usuario usuarioLogged = usuarioRepository.findById(this.usuario.getId());

        Usuario usuario = new Usuario(
            params.getEmail(),
            params.getSenha(),
            Role.valueOf(params.getRole())
        );

        usuario = usuarioRepository.persist(usuario);

        validateUniqueEmail(usuario, params.getEmail());
        return usuario;
    }

    public Usuario persist(Usuario usuario) {
        validateUniqueEmail(usuario, usuario.getEmail());
        return usuarioRepository.persist(usuario);
    }

    public Usuario update(long usuarioId, UsuarioParams params) {

        Usuario usuario = findByIdOrThrow(usuarioId);

        validateUniqueEmail(usuario, params.getEmail());

        usuario.update(
            params.getEmail(),
            params.hasPassword() ? params.getSenha() : null,
            Role.valueOf(params.getRole())
        );


        return usuarioRepository.persist(usuario);
    }

    private void validateUniqueEmail(Usuario usuario, String email) {
        if (usuarioRepository.existsUserWithEmail(usuario, email)) {
            throw new BusinessException("Já existe um usuário com o login %s", email);
        }
    }

    public Usuario updateSenha(String email, String novaSenha) {
        Usuario usuario = findByEmailOrThrow(email);
        return usuario.updateSenha(novaSenha);
    }

    public void delete(long usuarioId) {
        Usuario usuario = findByIdOrThrow(usuarioId);
        usuarioRepository.delete(usuario);
    }
}
