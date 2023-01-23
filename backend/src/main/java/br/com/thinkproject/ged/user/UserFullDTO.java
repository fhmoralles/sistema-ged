package br.com.thinkproject.ged.user;

import br.com.thinkproject.ged.client.Client;
import br.com.thinkproject.ged.infra.persistence.converters.StringTrimConverter;
import br.com.thinkproject.ged.user.client.UserClient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UserFullDTO {

    private Long id;
    private String name;
    private String type;
    private String email;
    private Client client;
    private List<Long> clients = new ArrayList<>();
    private Boolean active;
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;

    public UserFullDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.type = user.getType().toString();
        this.email = user.getEmail();
        this.client = user.getClient();

        if (user.getClients() != null) {
            this.clients = user.getClients()
                .stream().map(c -> c.getClient().getId()).collect(Collectors.toList());
        }
        this.active = user.getActive();

        if (user.getCreatedBy() != null) {
            this.createdBy = user.getCreatedBy().getName();
        }
        this.createdAt = user.getCreatedAt();

        if (user.getUpdatedBy() != null) {
            this.updatedBy = user.getUpdatedBy().getName();
        }
        this.updatedAt = user.getUpdatedAt();
        this.lastLogin = user.getLastLogin();
    }

    public static UserFullDTO ofEntity(User user) {
        return new UserFullDTO(user);
    }

    public static List<UserFullDTO> ofEntities(List<User> users) {
        return users.stream().map(UserFullDTO::new).collect(Collectors.toList());
    }

}
