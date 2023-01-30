package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientBasicDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class UserFullDTO {

    private Long id;
    private String name;
    private UserType type;
    private String email;
    private ClientBasicDTO client;
    private Boolean active;
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;

    private List<Long> clients = new ArrayList<>();
    
    public UserFullDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.type = user.getType();
        this.email = user.getEmail();

        if (user.getClient() != null) {
            this.client = ClientBasicDTO.ofEntity(user.getClient());
        }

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
