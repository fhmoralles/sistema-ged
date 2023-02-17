package br.com.thinkproject.ged.document.comment;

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

@Tag(name = "DocumentComment")
@Path("/document-comment")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
public class DocumentCommentResource {

    @Inject
    DocumentCommentService documentCommentService;

    @GET
    @Path("/{id}")
    public DocumentCommentDTO get(@PathParam("id") long documentCommentId) {
        DocumentComment usuario = documentCommentService.findByIdOrThrow(documentCommentId);
        return DocumentCommentDTO.ofEntity(usuario);
    }

    @GET
    public List<DocumentCommentDTO> list(@BeanParam @Valid DocumentCommentFilter filters) {
        var documentComments = documentCommentService.filter(filters);
        return DocumentCommentDTO.ofEntities(documentComments);
    }

    @GET
    @Path("/first/level")
    public List<DocumentCommentDTO> listFirstLevel(@BeanParam @Valid DocumentCommentFilter filters) {
        var documentComments = documentCommentService.filterFirstLevel(filters);
        return DocumentCommentDTO.ofEntities(documentComments);
    }

    @POST
    public DocumentCommentDTO create(@Valid DocumentCommentParams params) {
        var documentComment = documentCommentService.create(params);
        return DocumentCommentDTO.ofEntity(documentComment);
    }

    @PUT
    @Path("/{id}")
    public DocumentCommentDTO update(@PathParam("id") long documentCommentId, @Valid DocumentCommentParams params) {
        var documentComment = documentCommentService.update(documentCommentId, params);
        return DocumentCommentDTO.ofEntity(documentComment);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long documentCommentId) {
        documentCommentService.delete(documentCommentId);
    }

}
