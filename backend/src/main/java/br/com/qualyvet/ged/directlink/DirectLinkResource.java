package br.com.qualyvet.ged.directlink;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "Category")
@Path("/direct-link")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
public class DirectLinkResource {

    @Inject
    DirectLinkService directLinkService;

    @POST
    @Path("/token-validate")
    public DirectLinkDTO tokenValidate(@Valid DirectLinkParams params) {
        return directLinkService.tokenValidate(params.getToken());
    }

    @POST
    @Path("/token-generate")
    public DirectLinkDTO tokenGenerate(@Valid DirectLinkParams params) {
        return directLinkService.tokenGenerate(params.getType(), params.getId());
    }
    
}
