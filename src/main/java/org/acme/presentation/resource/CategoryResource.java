package org.acme.presentation.resource;

import io.quarkus.panache.common.Page;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;
import org.acme.application.service.CategoryService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.Optional;

/**
 * Recurso REST para Category
 * Expone endpoints para operaciones CRUD de categorías
 * 
 * Decisiones técnicas:
 * - Documentación OpenAPI completa
 * - Validaciones con Bean Validation
 * - Manejo de errores con códigos HTTP apropiados
 * - Soporte para paginación y filtros
 * - Separación clara entre DTOs de entrada y salida
 */
@Path("/api/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Categories", description = "Operations related to product categories")
public class CategoryResource {

    @Inject
    CategoryService categoryService;

    @POST
    @Operation(summary = "Create a new category", description = "Creates a new product category")
    @APIResponses({
        @APIResponse(responseCode = "201", description = "Category created successfully",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid input data"),
        @APIResponse(responseCode = "409", description = "Category with same name already exists")
    })
    public Response create(@Valid CreateCategoryDTO createCategoryDTO) {
        try {
            CategoryDTO created = categoryService.create(createCategoryDTO);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse(e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieves a category by its unique identifier")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Category found",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
        @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response findById(@Parameter(description = "Category ID") @PathParam("id") @NotBlank String id) {
        Optional<CategoryDTO> category = categoryService.findById(id);
        if (category.isPresent()) {
            return Response.ok(category.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Category not found with ID: " + id)).build();
    }

    @GET
    @Operation(summary = "Get all categories", description = "Retrieves all categories with pagination and filtering")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Categories retrieved successfully",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class)))
    })
    public Response findAll(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size,
            @Parameter(description = "Filter by name (partial match)") @QueryParam("name") String nameFilter,
            @Parameter(description = "Filter by active status") @QueryParam("active") Boolean activeFilter) {
        
        Page pageRequest = Page.of(page, size);
        List<CategoryDTO> categories;
        long totalCount;

        if (nameFilter != null || activeFilter != null) {
            categories = categoryService.findWithFilters(nameFilter, activeFilter, pageRequest);
            totalCount = categoryService.countWithFilters(nameFilter, activeFilter);
        } else {
            categories = categoryService.findAll(pageRequest);
            totalCount = categoryService.count();
        }

        PaginatedResponse<CategoryDTO> response = new PaginatedResponse<>(
                categories, page, size, totalCount);
        
        return Response.ok(response).build();
    }

    @GET
    @Path("/active")
    @Operation(summary = "Get active categories", description = "Retrieves only active categories")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Active categories retrieved successfully",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class)))
    })
    public Response findActive(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        if (page == 0 && size == 20) {
            // Sin paginación para casos simples
            List<CategoryDTO> categories = categoryService.findActive();
            return Response.ok(categories).build();
        } else {
            // Con paginación
            Page pageRequest = Page.of(page, size);
            List<CategoryDTO> categories = categoryService.findActive(pageRequest);
            long totalCount = categoryService.countActive();
            
            PaginatedResponse<CategoryDTO> response = new PaginatedResponse<>(
                    categories, page, size, totalCount);
            
            return Response.ok(response).build();
        }
    }

    @GET
    @Path("/search")
    @Operation(summary = "Search categories by name", description = "Searches categories by partial name match")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Search completed successfully",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class)))
    })
    public Response search(
            @Parameter(description = "Search term") @QueryParam("q") @NotBlank String searchTerm,
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<CategoryDTO> categories = categoryService.findByNameContaining(searchTerm, pageRequest);
        
        return Response.ok(categories).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update category", description = "Updates an existing category")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Category updated successfully",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid input data"),
        @APIResponse(responseCode = "404", description = "Category not found"),
        @APIResponse(responseCode = "409", description = "Category with same name already exists")
    })
    public Response update(@Parameter(description = "Category ID") @PathParam("id") @NotBlank String id,
                          @Valid CreateCategoryDTO updateCategoryDTO) {
        try {
            Optional<CategoryDTO> updated = categoryService.update(id, updateCategoryDTO);
            if (updated.isPresent()) {
                return Response.ok(updated.get()).build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Category not found with ID: " + id)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse(e.getMessage())).build();
        }
    }

    @PATCH
    @Path("/{id}/activate")
    @Operation(summary = "Activate category", description = "Activates a category")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Category activated successfully"),
        @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response activate(@Parameter(description = "Category ID") @PathParam("id") @NotBlank String id) {
        boolean activated = categoryService.activate(id);
        if (activated) {
            return Response.ok(new SuccessResponse("Category activated successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Category not found with ID: " + id)).build();
    }

    @PATCH
    @Path("/{id}/deactivate")
    @Operation(summary = "Deactivate category", description = "Deactivates a category")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Category deactivated successfully"),
        @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response deactivate(@Parameter(description = "Category ID") @PathParam("id") @NotBlank String id) {
        boolean deactivated = categoryService.deactivate(id);
        if (deactivated) {
            return Response.ok(new SuccessResponse("Category deactivated successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Category not found with ID: " + id)).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete category", description = "Soft deletes a category (deactivates it)")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Category deleted successfully"),
        @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response delete(@Parameter(description = "Category ID") @PathParam("id") @NotBlank String id) {
        boolean deleted = categoryService.delete(id);
        if (deleted) {
            return Response.ok(new SuccessResponse("Category deleted successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Category not found with ID: " + id)).build();
    }

    @GET
    @Path("/stats")
    @Operation(summary = "Get category statistics", description = "Retrieves statistics about categories")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public Response getStats() {
        long totalCount = categoryService.count();
        long activeCount = categoryService.countActive();
        
        CategoryStatsResponse stats = new CategoryStatsResponse(totalCount, activeCount);
        return Response.ok(stats).build();
    }

    // Clases auxiliares para respuestas
    public static class ErrorResponse {
        public String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
    }

    public static class SuccessResponse {
        public String message;
        
        public SuccessResponse(String message) {
            this.message = message;
        }
    }

    public static class CategoryStatsResponse {
        public long total;
        public long active;
        
        public CategoryStatsResponse(long total, long active) {
            this.total = total;
            this.active = active;
        }
    }

    public static class PaginatedResponse<T> {
        public List<T> content;
        public int page;
        public int size;
        public long totalElements;
        public int totalPages;
        
        public PaginatedResponse(List<T> content, int page, int size, long totalElements) {
            this.content = content;
            this.page = page;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = (int) Math.ceil((double) totalElements / size);
        }
    }
}
