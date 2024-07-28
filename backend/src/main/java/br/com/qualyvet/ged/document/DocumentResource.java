package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.document.file.clicked.DocumentFileClickedService;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import java.io.File;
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
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Tag(name = "Document")
@Path("/document")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class DocumentResource {

    private static final Logger LOG = Logger.getLogger(DocumentResource.class);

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
    public List<DocumentFullDTO> list(@BeanParam @Valid DocumentFilter filters) {
        var documents = documentService.filter(filters);
        return DocumentFullDTO.ofEntities(documents);
    }

    //@GET
    //@Path("/mass-change/{clientId}")
    //public List<DocumentMassChangeDTO> listMassChange(Long clientId) {
    //    var documents = documentService.listForMassChange(clientId);
    //    return DocumentMassChangeDTO.ofEntities(documents);
    //}
    
    @GET
    @Path("/client/{id}")
    public List<DocumentBasicDTO> listClient(@PathParam("id") long clientId) {
        var documents = documentService.filterByClient(clientId);
        return DocumentBasicDTO.ofEntities(documents);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<DocumentFullDTO> listPagination(@BeanParam @Valid DocumentFilter filters) {
        return documentService.filterPagination(filters);
    }

    @GET
    @Path("/paginated-client")
    public PaginationDTO<DocumentBasicDTO> listPaginationByLoggedInUserClients(
        @BeanParam @Valid DocumentFilter filters) {
        return documentService.filterPaginationByLoggedInUserClients(filters);
    }

    @GET
    @Path("/category")
    public List<DocumentBasicDTO> listCategory(@BeanParam @Valid DocumentFilter filters) {
        var documents = documentService.filterCategory(filters);
        return DocumentBasicDTO.ofEntities(documents);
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

    @PUT
    @Path("/mass-update")
    public void massUpdate(@Valid DocumentMassParams params) {
        documentService.massUpdate(params);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long documentId) {
        documentService.delete(documentId);
    }

    @DELETE
    @Path("/mass-delete/{ids}")
    public void delete(@PathParam("ids") String ids) {
        documentService.massDelete(ids);
    }
    
    @POST
    @Path("click/file/{id}")
    public void createClickFile(@PathParam("id") long documentFileId) {
        documentFileClickedService.create(documentFileId);
    }

    @GET
    @Path("/zip/{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFile(@PathParam("id") Long id) {
        File fileZiped = documentService.createZipFile(id);
        ResponseBuilder response = Response.ok(fileZiped, MediaType.APPLICATION_OCTET_STREAM);
        response.header("Content-Disposition", "attachment;filename=" + fileZiped.getName());
        return response.build();
    }

}
