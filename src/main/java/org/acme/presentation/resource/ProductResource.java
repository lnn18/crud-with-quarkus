package org.acme.presentation.resource;

import io.quarkus.panache.common.Page;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;
import org.acme.application.service.ProductService;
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
 * Recurso REST para Product - CRUD Básico
 * Expone solo los endpoints básicos para operaciones CRUD de productos
 */
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Products", description = "Basic CRUD operations for products")
public class ProductResource {

    @Inject
    ProductService productService;

    @POST
    @Operation(summary = "Create a new product", description = "Creates a new product")
    @APIResponses({
        @APIResponse(responseCode = "201", description = "Product created successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid input data"),
        @APIResponse(responseCode = "409", description = "Product with same SKU already exists")
    })
    public Response create(@Valid CreateProductDTO createProductDTO) {
        try {
            ProductDTO created = productService.create(createProductDTO);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse(e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a product by its unique identifier")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product found",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response findById(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id) {
        Optional<ProductDTO> product = productService.findById(id);
        if (product.isPresent()) {
            return Response.ok(product.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Product not found with ID: " + id)).build();
    }

    @GET
    @Operation(summary = "Get all products", description = "Retrieves all products with pagination")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findAll(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products = productService.findAll(pageRequest);
        long totalCount = productService.count();

        PaginatedResponse<ProductDTO> response = new PaginatedResponse<>(
                products, page, size, totalCount);
        
        return Response.ok(response).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update product", description = "Updates an existing product")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid input data"),
        @APIResponse(responseCode = "404", description = "Product not found"),
        @APIResponse(responseCode = "409", description = "Product with same SKU already exists")
    })
    public Response update(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id,
                          @Valid CreateProductDTO updateProductDTO) {
        try {
            Optional<ProductDTO> updated = productService.update(id, updateProductDTO);
            if (updated.isPresent()) {
                return Response.ok(updated.get()).build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Product not found with ID: " + id)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse(e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete product", description = "Soft deletes a product (deactivates it)")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product deleted successfully"),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response delete(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id) {
        boolean deleted = productService.delete(id);
        if (deleted) {
            return Response.ok(new SuccessResponse("Product deleted successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Product not found with ID: " + id)).build();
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
