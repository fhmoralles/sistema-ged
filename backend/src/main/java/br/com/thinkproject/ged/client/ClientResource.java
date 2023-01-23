package br.com.thinkproject.ged.client;

import br.com.thinkproject.ged.infra.jaxrs.upload.ByteArrayFile;
import br.com.thinkproject.ged.infra.jaxrs.upload.MultipartFormData;
import br.com.thinkproject.ged.infra.util.PaginationDTO;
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

@Tag(name = "Client")
@Path("/client")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class ClientResource {

    @Inject
    ClientService clientService;

    @GET
    @Path("/{id}")
    public ClientFullDTO get(@PathParam("id") long userId) {
        Client client = clientService.findByIdOrThrow(userId);
        return ClientFullDTO.ofEntity(client);
    }

    @GET
    public List<ClientFullDTO> list(@BeanParam @Valid ClientFilter filters) {
        var clients = clientService.filter(filters);
        return ClientFullDTO.ofEntities(clients);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<ClientFullDTO> listPagination(@BeanParam @Valid ClientFilter filters) {
        return clientService.filterPagination(filters);
    }

    @GET
    @Path("/active")
    public List<ClientFullDTO> listActive(@BeanParam @Valid ClientFilter filters) {
        return ClientFullDTO.ofEntities(clientService.filterActive(filters));
    }

    @POST
    @Consumes("multipart/form-data")
    public ClientFullDTO create(MultipartFormData formData) {
        ClientParams params = formData.getFromJson("client", ClientParams.class);
        params.setImageFile(extractedImageFile(params.getImage(), formData));

        var client = clientService.create(params);
        return ClientFullDTO.ofEntity(client);
    }

    @PUT
    @Path("/{id}")
    @Consumes("multipart/form-data")
    public ClientFullDTO update(@PathParam("id") long userId, MultipartFormData formData) {
        ClientParams params = formData.getFromJson("client", ClientParams.class);
        params.setImageFile(extractedImageFile(params.getImage(), formData));

        var client = clientService.update(userId, params);
        return ClientFullDTO.ofEntity(client);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long userId) {
        clientService.delete(userId);
    }

    private ByteArrayFile extractedImageFile(String imagemPath, MultipartFormData formData) {
        if (imagemPath != null && formData.hasKey(imagemPath)) {
            ByteArrayFile file = formData.getFile(imagemPath);
            return file;
        }
        return null;
    }
}
