package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.infra.util.PaginationDTO;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.BeanParam;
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
public class UserResource {

    @Inject
    UserService userService;

    @GET
    @Path("/{id}")
    public UserFullDTO get(@PathParam("id") long userId) {
        User usuario = userService.findByIdOrThrow(userId);
        return UserFullDTO.ofEntity(usuario);
    }

    @GET
    public List<UserBasicDTO> list(@BeanParam @Valid UserFilter filters) {
        var users = userService.filter(filters);
        return UserBasicDTO.ofEntities(users);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<UserBasicDTO> listPagination(@BeanParam @Valid UserFilter filters) {
        return userService.filterPagination(filters);
    }

    @POST
    public UserFullDTO create(@Valid UserParams params) {
        var user = userService.create(params);
        return UserFullDTO.ofEntity(user);
    }

    @PUT
    @Path("/{id}")
    public UserFullDTO update(@PathParam("id") long userId, @Valid UserParams params) {
        var user = userService.update(userId, params);
        return UserFullDTO.ofEntity(user);
    }

    @PUT
    @Path("/{id}/profile")
    public UserFullDTO updateProfile(@PathParam("id") long userId, @Valid UserProfileParams params) {
        var user = userService.updateProfile(userId, params);
        return UserFullDTO.ofEntity(user);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long userId) {
        userService.delete(userId);
    }

}
