package br.com.qualyvet.ged.auth;

import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserType;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class AuthResponse {

    private final Long id;
    private final String email;
    private final String type;
    private final String token;
    private final String name;

    private Boolean disallowDownload;
    private List<Long> clientsId = new ArrayList<>();

    public AuthResponse(User user, String token) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.type = user.getType().toString();
        this.token = token;
        this.name = user.getName();

        if (!user.getClients().isEmpty()) {
            this.clientsId = user.getClients().stream()
                .map(c -> c.getClient().getId())
                .collect(Collectors.toList());
            
            if (UserType.CLIENT.equals(user.getType())) {
                this.disallowDownload = 
                    user.getClients().get(0).getClient().getDisallowDownload();
            } else if (UserType.FISCAL.equals(user.getType())) {
                this.disallowDownload = user.getDisallowDownload();
            } else {
                this.disallowDownload = false;
            }
        }
    }

}
