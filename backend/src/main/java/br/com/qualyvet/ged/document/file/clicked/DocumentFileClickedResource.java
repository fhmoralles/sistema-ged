package br.com.qualyvet.ged.document.file.clicked;

import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "Document")
@Path("/document/file/clicked")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class DocumentFileClickedResource {

    @Inject
    DocumentFileClickedService documentFileClickedService;

    @GET
    @Path("/file/{id}")
    public List<DocumentFileClickedDTO> get(@PathParam("id") long fileId) {
        List<DocumentFileClicked> clicks = documentFileClickedService.filterByFile(fileId);
        return DocumentFileClickedDTO.ofEntities(clicks);
    }

}
