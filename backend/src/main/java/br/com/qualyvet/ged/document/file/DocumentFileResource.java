package br.com.qualyvet.ged.document.file;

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
import org.jboss.logging.Logger;

@Tag(name = "Document")
@Path("/document-file")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class DocumentFileResource {

    private static final Logger LOG = Logger.getLogger(DocumentFileResource.class);

    @Inject
    DocumentFileService documentFileService;

    @GET
    @Path("/{id}")
    public DocumentFileDTO get(@PathParam("id") long documentId) {
        DocumentFile documentFile = documentFileService.findByIdOrThrow(documentId);
        return DocumentFileDTO.ofEntity(documentFile);
    }

}
