package br.com.qualyvet.ged.dashboard;

import java.util.List;
import javax.annotation.security.RolesAllowed;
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

@Tag(name = "Dashboard")
@Path("/dashboard")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
@RolesAllowed("**")
public class DashboardResource {

    @Inject
    DashboardService dashboardService;

    @GET
    @Path("/chart/filter")
    public List<ChartFilterDTO> getDataChatFilter() {
        return dashboardService.getDataChatFilters();
    }
    
    @GET
    @Path("/chart/user/by/year/{year}/month/{month}")
    public List<ChartUserDTO> getDataChatUser(@PathParam("year") Integer year, @PathParam("month") Integer month) {
        return dashboardService.getDataChatUser(month, year);
    }

    @GET
    @Path("/chart/client/by/year/{year}/month/{month}")
    public List<ChartUserDTO> getDataChatClient(@PathParam("year") Integer year, @PathParam("month") Integer month) {
        return dashboardService.getDataChatClient(month, year);
    }
    
}
