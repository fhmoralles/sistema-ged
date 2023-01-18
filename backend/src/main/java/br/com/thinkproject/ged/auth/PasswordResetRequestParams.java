package br.com.thinkproject.ged.auth;

import javax.validation.constraints.NotBlank;

public class PasswordResetRequestParams {

    @NotBlank
    private String login;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

}
