package br.com.qualyvet.ged.category;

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
    public CategoryHierarchyFullDTO get(@PathParam("id") long categoryId) {
        Category usuario = categoryService.findByIdOrThrow(categoryId);
        return CategoryHierarchyFullDTO.ofEntity(usuario);
    }

    @GET
    public List<CategoryHierarchyBasicDTO> list(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filter(filters);
        return CategoryHierarchyBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/first/level")
    public List<CategoryHierarchyBasicDTO> listFirstLevel(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterFirstLevel(filters);
        return CategoryHierarchyBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/library/first/level")
    public List<CategoryBasicDTO> listLibraryFirstLevel(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterLibraryFirstLevel(filters.getSearch());
        return CategoryBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/library/children/{id}")
    public List<CategoryBasicDTO> listLibraryChildren(
            @PathParam("id") long categoryId, @BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterLibraryChildren(categoryId, filters.getSearch());
        return CategoryBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/collection/first/level/{clientId}")
    public List<CategoryBasicDTO> listCollectionFirstLevel(@PathParam("clientId") long clienteId) {
        var categorys = categoryService.filterCollectionFirstLevel(clienteId);
        return CategoryBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/collection/children/{id}/client/{clientId}")
    public List<CategoryBasicDTO> listCollectionChildren(@PathParam("id") long categoryId, 
            @PathParam("clientId") long clientId) {
        var categorys = categoryService.filterCollectionChildren(categoryId, clientId);
        return CategoryBasicDTO.ofEntities(categorys);
    }

    @GET
    @Path("/select/tree")
    public List<CategorySelectTreeDTO> listSelectTree(@BeanParam @Valid CategoryFilter filters) {
        var categorys = categoryService.filterFirstLevel(filters);
        return CategorySelectTreeDTO.ofEntities(categorys);
    }

    @POST
    public CategoryHierarchyFullDTO create(@Valid CategoryParams params) {
        var category = categoryService.create(params);
        return CategoryHierarchyFullDTO.ofEntity(category);
    }

    @PUT
    @Path("/{id}")
    public CategoryHierarchyFullDTO update(@PathParam("id") long categoryId, @Valid CategoryParams params) {
        var category = categoryService.update(categoryId, params);
        return CategoryHierarchyFullDTO.ofEntity(category);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") long categoryId) {
        categoryService.delete(categoryId);
    }

    @POST
    @Path("/link-generate")
    public CategoryLinkDTO linkGenerate(@Valid CategoryLinkParams params) {
        return categoryService.linkGenerate(params.getDocumentId(), params.getUserId());
    }
    
}
