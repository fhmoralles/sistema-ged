package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.user.Usuario;
import lombok.Getter;

@Getter
public class AuthResponse {

    private final Long id;
    private final String email;
    private final String role;
    private final String token;

    public AuthResponse(Usuario usuario, String token) {
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.role = usuario.getRole().toString();
        this.token = token;
    }

}
