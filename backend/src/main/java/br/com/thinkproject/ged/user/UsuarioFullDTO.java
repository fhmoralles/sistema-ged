package br.com.thinkproject.ged.user;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class UsuarioFullDTO {

    public Long id;
    public String email;
    public String role;

    public UsuarioFullDTO(Usuario usuario) {
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.role = usuario.getRole().toString();
    }

    public static UsuarioFullDTO ofEntity(Usuario usuario) {
        return new UsuarioFullDTO(usuario);
    }

    public static List<UsuarioFullDTO> ofEntities(List<Usuario> usuarios) {
        return usuarios.stream().map(UsuarioFullDTO::new).collect(Collectors.toList());
    }

}
