package org.acme.presentation.resource;

import io.quarkus.panache.common.Page;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Recurso REST para Product
 * Expone endpoints para operaciones CRUD de productos
 * 
 * Decisiones técnicas:
 * - Documentación OpenAPI completa
 * - Validaciones con Bean Validation
 * - Endpoints específicos para gestión de stock
 * - Filtros avanzados para búsquedas
 * - Manejo de errores robusto
 */
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Products", description = "Operations related to products")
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
    @Path("/sku/{sku}")
    @Operation(summary = "Get product by SKU", description = "Retrieves a product by its SKU")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product found",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response findBySku(@Parameter(description = "Product SKU") @PathParam("sku") @NotBlank String sku) {
        Optional<ProductDTO> product = productService.findBySku(sku);
        if (product.isPresent()) {
            return Response.ok(product.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Product not found with SKU: " + sku)).build();
    }

    @GET
    @Operation(summary = "Get all products", description = "Retrieves all products with pagination and filtering")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findAll(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size,
            @Parameter(description = "Filter by name (partial match)") @QueryParam("name") String nameFilter,
            @Parameter(description = "Filter by category ID") @QueryParam("categoryId") String categoryId,
            @Parameter(description = "Minimum price") @QueryParam("minPrice") @DecimalMin("0") BigDecimal minPrice,
            @Parameter(description = "Maximum price") @QueryParam("maxPrice") @DecimalMin("0") BigDecimal maxPrice,
            @Parameter(description = "Filter by stock availability") @QueryParam("inStock") Boolean inStock,
            @Parameter(description = "Filter by active status") @QueryParam("active") Boolean activeFilter) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products;
        long totalCount;

        if (nameFilter != null || categoryId != null || minPrice != null || 
            maxPrice != null || inStock != null || activeFilter != null) {
            products = productService.findWithFilters(nameFilter, categoryId, minPrice, 
                    maxPrice, inStock, activeFilter, pageRequest);
            totalCount = productService.countWithFilters(nameFilter, categoryId, minPrice, 
                    maxPrice, inStock, activeFilter);
        } else {
            products = productService.findAll(pageRequest);
            totalCount = productService.count();
        }

        PaginatedResponse<ProductDTO> response = new PaginatedResponse<>(
                products, page, size, totalCount);
        
        return Response.ok(response).build();
    }

    @GET
    @Path("/active")
    @Operation(summary = "Get active products", description = "Retrieves only active products")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Active products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findActive(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products = productService.findActive(pageRequest);
        long totalCount = productService.countActive();
        
        PaginatedResponse<ProductDTO> response = new PaginatedResponse<>(
                products, page, size, totalCount);
        
        return Response.ok(response).build();
    }

    @GET
    @Path("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieves products belonging to a specific category")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findByCategory(
            @Parameter(description = "Category ID") @PathParam("categoryId") @NotBlank String categoryId,
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products = productService.findByCategory(categoryId, pageRequest);
        long totalCount = productService.countByCategory(categoryId);
        
        PaginatedResponse<ProductDTO> response = new PaginatedResponse<>(
                products, page, size, totalCount);
        
        return Response.ok(response).build();
    }

    @GET
    @Path("/search")
    @Operation(summary = "Search products by name", description = "Searches products by partial name match")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Search completed successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response search(
            @Parameter(description = "Search term") @QueryParam("q") @NotBlank String searchTerm,
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products = productService.findByNameContaining(searchTerm, pageRequest);
        
        return Response.ok(products).build();
    }

    @GET
    @Path("/stock/in")
    @Operation(summary = "Get products in stock", description = "Retrieves products that have stock available")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products in stock retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findInStock() {
        List<ProductDTO> products = productService.findInStock();
        return Response.ok(products).build();
    }

    @GET
    @Path("/stock/out")
    @Operation(summary = "Get products out of stock", description = "Retrieves products that are out of stock")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products out of stock retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findOutOfStock() {
        List<ProductDTO> products = productService.findOutOfStock();
        return Response.ok(products).build();
    }

    @GET
    @Path("/price-range")
    @Operation(summary = "Get products by price range", description = "Retrieves products within a specific price range")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class)))
    })
    public Response findByPriceRange(
            @Parameter(description = "Minimum price") @QueryParam("min") @NotNull @DecimalMin("0") BigDecimal minPrice,
            @Parameter(description = "Maximum price") @QueryParam("max") @NotNull @DecimalMin("0") BigDecimal maxPrice,
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") @Min(1) int size) {
        
        Page pageRequest = Page.of(page, size);
        List<ProductDTO> products = productService.findByPriceRange(minPrice, maxPrice, pageRequest);
        
        return Response.ok(products).build();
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

    @PATCH
    @Path("/{id}/activate")
    @Operation(summary = "Activate product", description = "Activates a product")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product activated successfully"),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response activate(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id) {
        boolean activated = productService.activate(id);
        if (activated) {
            return Response.ok(new SuccessResponse("Product activated successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Product not found with ID: " + id)).build();
    }

    @PATCH
    @Path("/{id}/deactivate")
    @Operation(summary = "Deactivate product", description = "Deactivates a product")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Product deactivated successfully"),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response deactivate(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id) {
        boolean deactivated = productService.deactivate(id);
        if (deactivated) {
            return Response.ok(new SuccessResponse("Product deactivated successfully")).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Product not found with ID: " + id)).build();
    }

    @PATCH
    @Path("/{id}/stock/add")
    @Operation(summary = "Add stock", description = "Adds stock to a product")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Stock added successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid quantity"),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response addStock(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id,
                            @Parameter(description = "Quantity to add") @QueryParam("quantity") @NotNull @Min(1) Integer quantity) {
        try {
            Optional<ProductDTO> updated = productService.addStock(id, quantity);
            if (updated.isPresent()) {
                return Response.ok(updated.get()).build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Product not found with ID: " + id)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage())).build();
        }
    }

    @PATCH
    @Path("/{id}/stock/reduce")
    @Operation(summary = "Reduce stock", description = "Reduces stock from a product")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Stock reduced successfully",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @APIResponse(responseCode = "400", description = "Invalid quantity or insufficient stock"),
        @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response reduceStock(@Parameter(description = "Product ID") @PathParam("id") @NotBlank String id,
                               @Parameter(description = "Quantity to reduce") @QueryParam("quantity") @NotNull @Min(1) Integer quantity) {
        try {
            Optional<ProductDTO> updated = productService.reduceStock(id, quantity);
            if (updated.isPresent()) {
                return Response.ok(updated.get()).build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Product not found with ID: " + id)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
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

    @GET
    @Path("/stats")
    @Operation(summary = "Get product statistics", description = "Retrieves statistics about products")
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public Response getStats() {
        long totalCount = productService.count();
        long activeCount = productService.countActive();
        
        ProductStatsResponse stats = new ProductStatsResponse(totalCount, activeCount);
        return Response.ok(stats).build();
    }

    // Clases auxiliares para respuestas (reutilizando las de CategoryResource)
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

    public static class ProductStatsResponse {
        public long total;
        public long active;
        
        public ProductStatsResponse(long total, long active) {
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
