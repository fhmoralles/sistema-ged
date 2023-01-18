package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.infra.mail.EmailService;
import br.com.thinkproject.ged.user.Usuario;
import br.com.thinkproject.ged.user.UsuarioService;
import io.quarkus.security.UnauthorizedException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class AuthService {

    @Inject
    UsuarioService usuarioService;

    @Inject
    TokenIssuer tokenIssuer;

    @Inject
    EmailService emailService;

    @Inject
    @CurrentUser
    Usuario usuarioLogado;

    public AuthResponse authenticateWithToken(String token) {
        String email = tokenIssuer.validateAndGetSubjectEmail(token);
        Usuario usuario = usuarioService.findByEmailOrThrow(email);
        String newToken = tokenIssuer.issueForLogin(usuario, false);
        return new AuthResponse(usuario, newToken);
    }

    public AuthResponse authenticate(String email, String password, Boolean keepConnected) {

        Usuario user = usuarioService.findByEmail(email)
            .filter(u -> u.passwordMatches(password))
            //.filter(Usuario::getActive)
            .orElseThrow(() -> new UnauthorizedException("Usuário Inválido!"));

        String token = tokenIssuer.issueForLogin(user, keepConnected);
        return new AuthResponse(user, token);
    }

    public void requestPasswordReset(String login) {
        Usuario user = usuarioService.findByEmailOrThrow(login);
        // user.verificarAtivo();
        String token = tokenIssuer.issueForPasswordReset(user);
        emailService.sendPasswordRequestEmail(user.getEmail(), token);
    }

    public AuthResponse updatePassword(String token, String novaSenha) {
        String email = tokenIssuer.validateAndGetSubjectEmail(token);
        Usuario user = usuarioService.updateSenha(email, novaSenha);

        return authenticate(user.getEmail(), novaSenha, false);
    }

    public void logout() {
        try {
            System.out.println(usuarioLogado.getId() + " -- " + usuarioLogado.getEmail());
        } catch (IllegalArgumentException e) {
            System.out.println("ERRO");
        }
    }
}
