package br.com.qualyvet.ged.subject;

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

@Tag(name = "Subject")
@Path("/subject")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class SubjectResource {

    @Inject
    SubjectService subjectService;

    @GET
    @Path("/{id}")
    public SubjectDTO get(@PathParam("id") long subjectId) {
        Subject usuario = subjectService.findByIdOrThrow(subjectId);
        return SubjectDTO.ofEntity(usuario);
    }

    @GET
    public List<SubjectDTO> list(@BeanParam @Valid SubjectFilter filters) {
        var subjects = subjectService.filter(filters);
        return SubjectDTO.ofEntities(subjects);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<SubjectDTO> listPagination(@BeanParam @Valid SubjectFilter filters) {
        return subjectService.filterPagination(filters);
    }

    @POST
    public SubjectDTO create(@Valid SubjectParams params) {
        var subject = subjectService.create(params);
        return SubjectDTO.ofEntity(subject);
    }

    @PUT
    @Path("/{id}")
    public SubjectDTO update(@PathParam("id") long subjectId, @Valid SubjectParams params) {
        var subject = subjectService.update(subjectId, params);
        return SubjectDTO.ofEntity(subject);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long subjectId) {
        subjectService.delete(subjectId);
    }

}
