package br.com.qualyvet.ged.user;

import java.util.ArrayList;
import java.util.List;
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

    private List<Long> clients = new ArrayList<>();

    private List<Long> categories = new ArrayList<>();
    
    @NotNull
    private Boolean active;
    
    @NotNull
    private Boolean disallowDownload;

    public boolean hasPassword() {
        return this.password != null && !this.password.isBlank();
    }
}
