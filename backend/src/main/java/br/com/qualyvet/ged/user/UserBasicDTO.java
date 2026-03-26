package br.com.qualyvet.ged.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class UserBasicDTO {

    public Long id;
    private String name;
    private String type;
    private Boolean active;
    private Boolean disallowDownload;
    private LocalDateTime lastLogin;

    public UserBasicDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.type = user.getType().toString();
        this.active = user.getActive();
        this.disallowDownload = user.getDisallowDownload();
        this.lastLogin = user.getLastLogin();
    }

    public static UserBasicDTO ofEntity(User user) {
        return new UserBasicDTO(user);
    }

    public static List<UserBasicDTO> ofEntities(List<User> users) {
        return users.stream().map(UserBasicDTO::new).collect(Collectors.toList());
    }

}
