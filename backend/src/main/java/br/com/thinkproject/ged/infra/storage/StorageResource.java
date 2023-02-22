package br.com.thinkproject.ged.infra.storage;

import javax.enterprise.context.RequestScoped;
import javax.transaction.Transactional;
import javax.ws.rs.Path;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "Storage")
@Path("/storage")
@Transactional
@RequestScoped
public class StorageResource {

    /*
     * private static final String ATTACHMENT_FILENAME = "attachment; filename=%s";
     * private static final String CONTENT_DISPOSITION = "Content-Disposition";
     *
     * @Inject StorageService storageService;
     *
     * @GET
     *
     * @Path("/{name}")
     *
     * @Produces(MediaType.APPLICATION_OCTET_STREAM) public Response
     * get(@PathParam("name") String name) {
     *
     * return storageService.getFile(name) .map(this::toResponse) .orElseThrow(() ->
     * new NotFoundException(String.format("Arquivo '%s' não encontrado.", name)));
     *
     * }
     *
     * private Response toResponse(ByteArrayFile file) { return
     * Response.ok(file.getBytes()) .header(CONTENT_DISPOSITION,
     * String.format(ATTACHMENT_FILENAME, file.getFileName())) .build(); }
     */

}
