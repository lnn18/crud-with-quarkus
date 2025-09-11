package org.acme.application.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * DTO para crear Product
 * Objeto de transferencia de datos para la creación de productos
 * 
 * Decisiones técnicas:
 * - DTO específico para creación (sin ID, timestamps)
 * - Referencia a categoría por ID string
 * - Validaciones estrictas para datos de entrada
 * - BigDecimal para precios (precisión monetaria)
 */
public class CreateProductDTO {

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    private String name;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be positive or zero")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;

    @Min(value = 0, message = "Stock quantity must be non-negative")
    private Integer stockQuantity = 0;

    @Size(max = 50, message = "SKU must not exceed 50 characters")
    private String sku;

    private String categoryId;

    // Constructores
    public CreateProductDTO() {}

    public CreateProductDTO(String name, String description, BigDecimal price, 
                           Integer stockQuantity, String sku, String categoryId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.sku = sku;
        this.categoryId = categoryId;
    }

    // Getters y Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    // equals, hashCode y toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreateProductDTO that = (CreateProductDTO) o;
        return Objects.equals(name, that.name) && 
               Objects.equals(description, that.description) && 
               Objects.equals(price, that.price) && 
               Objects.equals(stockQuantity, that.stockQuantity) && 
               Objects.equals(sku, that.sku) && 
               Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, price, stockQuantity, sku, categoryId);
    }

    @Override
    public String toString() {
        return "CreateProductDTO{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", sku='" + sku + '\'' +
                ", categoryId='" + categoryId + '\'' +
                '}';
    }
}
