package br.com.thinkproject.ged.auth;

import br.com.thinkproject.ged.user.User;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class AuthResponse {

    private final Long id;
    private final String email;
    private final String role;
    private final String token;

    private List<Long> clientsId = new ArrayList<>();

    public AuthResponse(User user, String token) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.role = user.getType().toString();
        this.token = token;

        if (!user.getClients().isEmpty()) {
            this.clientsId = user.getClients().stream().map(u -> u.getId())
                .collect(Collectors.toList());
        }
    }

}
