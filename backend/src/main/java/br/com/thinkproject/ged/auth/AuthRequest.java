package br.com.thinkproject.ged.auth;

import javax.validation.constraints.NotBlank;

public class AuthRequest {

    @NotBlank
    private String login;

    @NotBlank
    private String password;

    private Boolean manterConectado = false;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getManterConectado() {
        return manterConectado;
    }

    public void setManterConectado(Boolean manterConectado) {
        this.manterConectado = manterConectado;
    }
}
