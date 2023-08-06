package br.com.qualyvet.ged.report.access;

import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Tag(name = "Report")
@Path("/report")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class ReportAccessResource {

    private static final Logger LOG = Logger.getLogger(ReportAccessResource.class);

    @Inject
    ReportAccessService reportAccessService;

    @GET
    @Path("/access")
    public List<ReportAccessDTO> gerenate(@BeanParam @Valid ReportAccessFilter filters) {
        return reportAccessService.gerenate(filters);
    }

}
