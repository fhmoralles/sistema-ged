package br.com.thinkproject.ged.auth;

import javax.annotation.security.PermitAll;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "Management - Auth")
@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
@PermitAll
public class AuthResource {

    @Inject
    AuthService authService;

    @POST
    @Path("/login")
    public AuthResponse login(@Valid AuthRequest authRequest) {
        return authService.authenticate(
            authRequest.getLogin(),
            authRequest.getPassword(),
            authRequest.getManterConectado()
        );
    }

    @POST
    @Path("/authenticate/{token}")
    public AuthResponse authenticateWithToken(@PathParam("token") String token) {
        return authService.authenticateWithToken(token);
    }

    @POST
    @Path("/password-reset-request")
    public void requestPasswordReset(@Valid PasswordResetRequestParams params) {
        authService.requestPasswordReset(params.getLogin());
    }

    @POST
    @Path("/password")
    public AuthResponse updatePassword(@Valid UpdatePasswordParams params) {
        return authService.updatePassword(params.getToken(), params.getNewPassword());
    }

    @POST
    @Path("/logout")
    public void logout() {
        authService.logout();
    }

}
