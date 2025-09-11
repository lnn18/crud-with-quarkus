package org.acme.domain.document;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.mongodb.panache.common.MongoEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Documento Category para MongoDB
 * Representa las categorías de productos en MongoDB
 * 
 * Decisiones técnicas:
 * - Uso de MongoEntity para integración con Panache
 * - ObjectId como identificador único
 * - Validaciones consistentes con la entidad JPA
 * - Timestamps manuales para control total
 */
@MongoEntity(collection = "categories")
public class CategoryDocument {

    public ObjectId id;

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must not exceed 100 characters")
    public String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    public String description;

    public Boolean active = true;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    // Constructores
    public CategoryDocument() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public CategoryDocument(String name, String description) {
        this();
        this.name = name;
        this.description = description;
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

    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    // Métodos de utilidad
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

    // equals, hashCode y toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoryDocument that = (CategoryDocument) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CategoryDocument{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
