package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.document.file.clicked.DocumentFileClickedService;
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

@Tag(name = "Document")
@Path("/document")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class DocumentResource {

    @Inject
    DocumentService documentService;
    @Inject
    DocumentFileClickedService documentFileClickedService;

    @GET
    @Path("/{id}")
    public DocumentFullDTO get(@PathParam("id") long documentId) {
        Document usuario = documentService.findByIdOrThrow(documentId);
        return DocumentFullDTO.ofEntity(usuario);
    }

    @GET
    public List<DocumentBasicDTO> list(@BeanParam @Valid DocumentFilter filters) {
        var documents = documentService.filter(filters);
        return DocumentBasicDTO.ofEntities(documents);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<DocumentBasicDTO> listPagination(@BeanParam @Valid DocumentFilter filters) {
        return documentService.filterPagination(filters);
    }

    @POST
    public DocumentFullDTO create(@Valid DocumentParams params) {
        var document = documentService.create(params);
        return DocumentFullDTO.ofEntity(document);
    }

    @PUT
    @Path("/{id}")
    public DocumentFullDTO update(@PathParam("id") long documentId, @Valid DocumentParams params) {
        var document = documentService.update(documentId, params);
        return DocumentFullDTO.ofEntity(document);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long documentId) {
        documentService.delete(documentId);
    }

    @POST
    @Path("click/file/{id}")
    public void createClickFile(@PathParam("id") long documentFileId) {
        documentFileClickedService.create(documentFileId);
    }

}
