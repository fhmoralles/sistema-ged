package br.com.thinkproject.ged.user;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "User")
@Path("/user")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class UsuarioResource {

    @Inject
    UsuarioService usuarioService;

    @GET
    @Path("/{id}")
    public UsuarioFullDTO get(@PathParam("id") long userId) {
        Usuario usuario = usuarioService.findByIdOrThrow(userId);
        return UsuarioFullDTO.ofEntity(usuario);
    }

    //    @GET
    //    public List<UserBasicDTO> list(@BeanParam @Valid UserFilter filters) {
    //        var users = usuarioService.filter(filters);
    //        return UserBasicDTO.ofEntities(users);
    //    }

    @POST
    public UsuarioFullDTO create(@Valid UsuarioParams params) {
        var user = usuarioService.create(params);
        return UsuarioFullDTO.ofEntity(user);
    }

    @PUT
    @Path("/{id}")
    public UsuarioFullDTO update(@PathParam("id") long userId, @Valid UsuarioParams params) {
        var user = usuarioService.update(userId, params);
        return UsuarioFullDTO.ofEntity(user);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long userId) {
        usuarioService.delete(userId);
    }

}
