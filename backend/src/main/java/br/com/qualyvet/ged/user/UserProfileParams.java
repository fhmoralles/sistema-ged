package br.com.qualyvet.ged.user;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserProfileParams {

    @NotBlank
    private String name;

    @NotBlank
    private String email;

    private String password;

}
