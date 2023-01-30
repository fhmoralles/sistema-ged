package br.com.qualyvet.ged.auth;

import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

@RequestScoped
public class CurrentUserProducer {

    @Inject
    JsonWebToken jwt;

    @Inject
    UserService userService;

    //@Produces
    @RequestScoped
    @CurrentUser
    public User currentUser() {
        String email = jwt.getSubject();
        return userService.findByEmail(email).orElseThrow();
    }

}
