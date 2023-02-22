package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.infra.mail.EmailService;
import br.com.thinkproject.ged.user.User;
import br.com.thinkproject.ged.user.UserService;
import io.quarkus.security.UnauthorizedException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class AuthService {

    @Inject
    UserService userService;

    @Inject
    TokenIssuer tokenIssuer;

    @Inject
    EmailService emailService;

    @Inject
    @CurrentUser
    User usuarioLogado;

    public AuthResponse authenticateWithToken(String token) {
        String email = tokenIssuer.validateAndGetSubjectEmail(token);
        User usuario = userService.findByEmailOrThrow(email);
        String newToken = tokenIssuer.issueForLogin(usuario, false);
        return new AuthResponse(usuario, newToken);
    }

    public AuthResponse authenticate(String email, String password, Boolean keepConnected) {

        User user = userService.findByEmail(email)
            .filter(u -> u.passwordMatches(password))
            .filter(User::getActive)
            .orElseThrow(() -> new UnauthorizedException("Usuário Inválido!"));

        String token = tokenIssuer.issueForLogin(user, keepConnected);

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
            System.out.println(usuarioLogado.getId() + " -- " + usuarioLogado.getEmail());
        } catch (IllegalArgumentException e) {
            System.out.println("ERRO");
        }
    }
}
