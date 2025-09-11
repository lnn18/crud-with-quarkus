package org.acme.domain.document;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.mongodb.panache.common.MongoEntity;
import jakarta.validation.constraints.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Documento Product para MongoDB
 * Representa los productos en MongoDB
 * 
 * Decisiones técnicas:
 * - Uso de MongoEntity para integración con Panache
 * - ObjectId como identificador único
 * - Referencia a categoría por ObjectId (no embebida)
 * - Validaciones consistentes con la entidad JPA
 * - BigDecimal para precios (precisión monetaria)
 */
@MongoEntity(collection = "products")
public class ProductDocument {

    public ObjectId id;

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    public String name;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    public String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be positive or zero")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    public BigDecimal price;

    @Min(value = 0, message = "Stock quantity must be non-negative")
    public Integer stockQuantity = 0;

    @Size(max = 50, message = "SKU must not exceed 50 characters")
    public String sku;

    public ObjectId categoryId;

    public Boolean active = true;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    // Constructores
    public ProductDocument() {
        this.active = true;
        this.stockQuantity = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public ProductDocument(String name, String description, BigDecimal price, Integer stockQuantity) {
        this();
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    // Métodos de negocio
    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(this.active);
    }

    public boolean isInStock() {
        return this.stockQuantity != null && this.stockQuantity > 0;
    }

    public void addStock(Integer quantity) {
        if (quantity > 0) {
            this.stockQuantity = (this.stockQuantity == null ? 0 : this.stockQuantity) + quantity;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public boolean reduceStock(Integer quantity) {
        if (quantity > 0 && this.stockQuantity != null && this.stockQuantity >= quantity) {
            this.stockQuantity -= quantity;
            this.updatedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    // Métodos de utilidad para ObjectId
    @BsonIgnore
    @JsonIgnore
    public String getIdAsString() {
        return id != null ? id.toHexString() : null;
    }

    @BsonIgnore
    @JsonIgnore
    public void setIdFromString(String idString) {
        if (idString != null && !idString.isEmpty()) {
            this.id = new ObjectId(idString);
        }
    }

    public String getCategoryIdAsString() {
        return categoryId != null ? categoryId.toHexString() : null;
    }

    public void setCategoryIdFromString(String categoryIdString) {
        if (categoryIdString != null && !categoryIdString.isEmpty()) {
            this.categoryId = new ObjectId(categoryIdString);
        }
    }

    // equals, hashCode y toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDocument that = (ProductDocument) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ProductDocument{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", sku='" + sku + '\'' +
                ", categoryId=" + categoryId +
                ", active=" + active +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
