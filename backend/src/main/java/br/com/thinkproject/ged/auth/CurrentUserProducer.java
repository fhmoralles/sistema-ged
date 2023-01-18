package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.user.Usuario;
import br.com.thinkproject.ged.user.UsuarioService;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

@RequestScoped
public class CurrentUserProducer {

    @Inject
    JsonWebToken jwt;

    @Inject
    UsuarioService usuarioService;

    //@Produces
    @RequestScoped
    @CurrentUser
    public Usuario currentUser() {
        String email = jwt.getSubject();
        return usuarioService.findByEmail(email).orElseThrow();
    }

}
