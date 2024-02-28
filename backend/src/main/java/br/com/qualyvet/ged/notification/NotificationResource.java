package br.com.qualyvet.ged.notification;

import java.util.List;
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

@Tag(name = "Notification")
@Path("/notification")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class NotificationResource {

    @Inject
    NotificationService notificationService;

    @GET
    @Path("/{id}")
    public NotificationDTO get(@PathParam("id") long notificationId) {
        Notification usuario = notificationService.findByIdOrThrow(notificationId);
        return NotificationDTO.ofEntity(usuario);
    }

    @GET
    public List<NotificationDTO> list() {
        List<Notification> notificationses = notificationService.filter();
        return NotificationDTO.ofEntities(notificationses);
    }

    @POST
    public NotificationDTO create(@Valid NotificationParams params) {
        var notification = notificationService.create(params);
        return NotificationDTO.ofEntity(notification);
    }

    @PUT
    @Path("/read/{id}")
    public void markAsRead(@PathParam("id") long notificationId) {
        notificationService.markAsRead(notificationId);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long notificationId) {
        notificationService.delete(notificationId);
    }

}
