package br.com.qualyvet.ged.auth;

import javax.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class AuthRequest {

    @NotBlank
    private String login;

    @NotBlank
    private String password;

}
