package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.user.User;
import lombok.Getter;

@Getter
public class AuthResponse {

    private final Long id;
    private final String email;
    private final String role;
    private final String token;

    public AuthResponse(User user, String token) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.role = user.getType().toString();
        this.token = token;
    }

}
