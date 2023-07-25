package br.com.qualyvet.ged.auth;

import br.com.qualyvet.ged.infra.mail.EmailService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import io.quarkus.security.UnauthorizedException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import org.jboss.logging.Logger;

@ApplicationScoped
@Transactional
public class AuthService {

    private static final Logger LOG = Logger.getLogger(AuthService.class);
    
    @Inject
    UserService userService;

    @Inject
    TokenIssuer tokenIssuer;

    @Inject
    EmailService emailService;

    @Inject
    @CurrentUser
    User usuarioLogado;

    public AuthResponse authenticateWithToken(String token, Boolean keepConnected) {
        String email = tokenIssuer.validateAndGetSubjectEmail(token);
        User usuario = userService.findByEmailOrThrow(email);
        String newToken = tokenIssuer.issueForLogin(usuario, keepConnected);
        return new AuthResponse(usuario, newToken);
    }

    public AuthResponse authenticate(String email, String password, Boolean keepConnected) {

        User user = userService.findByEmail(email)
            .filter(u -> u.passwordMatches(password))
            .filter(User::getActive)
            .orElseThrow(() -> new UnauthorizedException("Usuário Inválido!"));

        String token = tokenIssuer.issueForLogin(user, true);

        userService.updateLastLoginToNow(user);
        return new AuthResponse(user, token);
    }

    public void requestPasswordReset(String login) {
        User user = userService.findByEmailOrThrow(login);
        // user.verificarAtivo();
        String token = tokenIssuer.issueForPasswordReset(user);
        emailService.sendPasswordRequestEmail(user.getEmail(), token);
    }

    public AuthResponse updatePassword(String token, String novaSenha) {
        String email = tokenIssuer.validateAndGetSubjectEmail(token);
        User user = userService.updateSenha(email, novaSenha);

        return authenticate(user.getEmail(), novaSenha, false);
    }

    public void logout() {
        try {
            LOG.info(usuarioLogado.getId() + " -- " + usuarioLogado.getEmail());
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
    }
}
