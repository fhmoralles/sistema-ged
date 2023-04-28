package br.com.qualyvet.ged.news;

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

@Tag(name = "News")
@Path("/news")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class NewsResource {

    @Inject
    NewsService newsService;

    @GET
    @Path("/{id}")
    public NewsDTO get(@PathParam("id") long newsId) {
        News usuario = newsService.findByIdOrThrow(newsId);
        return NewsDTO.ofEntity(usuario);
    }

    @GET
    public List<NewsDTO> list(@BeanParam @Valid NewsFilter filters) {
        var newss = newsService.filter(filters);
        return NewsDTO.ofEntities(newss);
    }

    @GET
    @Path("/paginated")
    public PaginationDTO<NewsDTO> listPagination(@BeanParam @Valid NewsFilter filters) {
        return newsService.filterPagination(filters);
    }

    @POST
    public NewsDTO create(@Valid NewsParams params) {
        var news = newsService.create(params);
        return NewsDTO.ofEntity(news);
    }

    @PUT
    @Path("/{id}")
    public NewsDTO update(@PathParam("id") long newsId, @Valid NewsParams params) {
        var news = newsService.update(newsId, params);
        return NewsDTO.ofEntity(news);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long newsId) {
        newsService.delete(newsId);
    }

}
