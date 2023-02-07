package br.com.thinkproject.ged.category;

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

@Tag(name = "Category")
@Path("/category")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Transactional
@RequestScoped
//@RolesAllowed({Role.ADMIN_ROLE, Role.OPERADOR_ROLE, Role.BENEFICIARIO_ROLE, Role.PROFISSIONAL_ROLE,
//Role.PRESTADOR_ROLE})
public class CategoryResource {

    @Inject
    CategoryService categoryService;

    @GET
    @Path("/{id}")
    public CategoryDTO get(@PathParam("id") long categoryId) {
        Category usuario = categoryService.findByIdOrThrow(categoryId);
        return CategoryDTO.ofEntity(usuario);
    }

    @GET
    public List<CategoryDTO> list(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filter(filters);
        return CategoryDTO.ofEntities(categorys);
    }

    @GET
    @Path("/first/level")
    public List<CategoryDTO> listFirstLevel(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterFirstLevel(filters);
        return CategoryDTO.ofEntities(categorys);
    }

    @GET
    @Path("/select/tree")
    public List<CategorySelectTreeDTO> listSelectTree(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterFirstLevel(filters);
        return CategorySelectTreeDTO.ofEntities(categorys);
    }

    @POST
    public CategoryDTO create(@Valid CategoryParams params) {
        var category = categoryService.create(params);
        return CategoryDTO.ofEntity(category);
    }

    @PUT
    @Path("/{id}")
    public CategoryDTO update(@PathParam("id") long categoryId, @Valid CategoryParams params) {
        var category = categoryService.update(categoryId, params);
        return CategoryDTO.ofEntity(category);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long categoryId) {
        categoryService.delete(categoryId);
    }

}
