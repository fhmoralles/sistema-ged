package br.com.thinkproject.ged.user;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserParams {

    @NotBlank
    private String name;

    @NotNull
    private UserType type;

    @NotBlank
    private String email;

    private String password;

    private Long clientId;

    private List<Long> clients = new ArrayList<>();

    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active;

    public boolean hasPassword() {
        return this.password != null && !this.password.isBlank();
    }
}
