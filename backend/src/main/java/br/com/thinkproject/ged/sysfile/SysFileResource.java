package br.com.thinkproject.ged.sysfile;

import br.com.thinkproject.ged.infra.jaxrs.upload.MultipartFormData;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "SysFile")
@Path("/sysfile")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
public class SysFileResource {

    @Inject
    SysFileService sysFileService;

    @POST
    @Consumes("multipart/form-data")
    public SysFileDTO create(MultipartFormData formData) {
        SysFileParams params = formData.getFromJson("sysfile", SysFileParams.class);
        return SysFileDTO.ofEntity(sysFileService.extractedAndCreateFile(params, formData));
    }

    @PUT
    @Path("/{id}")
    @Consumes("multipart/form-data")
    public SysFileDTO update(@PathParam("id") long sysFileId, MultipartFormData formData) {
        SysFileParams params = formData.getFromJson("sysfile", SysFileParams.class);
        return SysFileDTO.ofEntity(sysFileService.extractedAndUpdateFile(sysFileId, params, formData));
    }

}
