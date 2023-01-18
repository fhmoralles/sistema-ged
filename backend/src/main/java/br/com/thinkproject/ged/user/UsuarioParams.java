package br.com.thinkproject.ged.user;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UsuarioParams {

    @NotBlank
    private String email;

    private String senha;

    @NotBlank
    private String role;

    public boolean hasPassword() {
        return this.senha != null && !this.senha.isBlank();
    }
}
