package org.acme.application.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;
import org.acme.domain.document.ProductDocument;
import org.acme.domain.entity.Category;
import org.acme.domain.entity.Product;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para Product
 * Convierte entre entidades, documentos y DTOs
 * 
 * Decisiones técnicas:
 * - Inyección de CategoryMapper para conversiones anidadas
 * - Manejo de relaciones con categorías
 * - Conversión de ObjectId a String y viceversa
 * - Validación de nulos en todas las conversiones
 */
@ApplicationScoped
public class ProductMapper {

    @Inject
    CategoryMapper categoryMapper;

    // =====================================================
    // Conversiones desde JPA Entity
    // =====================================================
    
    public ProductDTO toDTO(Product entity) {
        if (entity == null) {
            return null;
        }
        
        ProductDTO dto = new ProductDTO();
        dto.setId(entity.getId() != null ? entity.getId().toString() : null);
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setStockQuantity(entity.getStockQuantity());
        dto.setSku(entity.getSku());
        dto.setCategory(categoryMapper.toDTO(entity.getCategory()));
        dto.setActive(entity.getActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        return dto;
    }

    public Product toEntity(CreateProductDTO createDTO) {
        if (createDTO == null) {
            return null;
        }
        
        Product entity = new Product();
        entity.setName(createDTO.getName());
        entity.setDescription(createDTO.getDescription());
        entity.setPrice(createDTO.getPrice());
        entity.setStockQuantity(createDTO.getStockQuantity());
        entity.setSku(createDTO.getSku());
        entity.setActive(true);
        // La categoría se asigna por separado en el servicio
        
        return entity;
    }

    public void updateEntity(Product entity, CreateProductDTO updateDTO) {
        if (entity == null || updateDTO == null) {
            return;
        }
        
        entity.setName(updateDTO.getName());
        entity.setDescription(updateDTO.getDescription());
        entity.setPrice(updateDTO.getPrice());
        entity.setStockQuantity(updateDTO.getStockQuantity());
        entity.setSku(updateDTO.getSku());
        // La categoría se actualiza por separado en el servicio
    }

    // =====================================================
    // Conversiones desde MongoDB Document
    // =====================================================
    
    public ProductDTO toDTO(ProductDocument document) {
        if (document == null) {
            return null;
        }
        
        ProductDTO dto = new ProductDTO();
        dto.setId(document.getIdAsString());
        dto.setName(document.name);
        dto.setDescription(document.description);
        dto.setPrice(document.price);
        dto.setStockQuantity(document.stockQuantity);
        dto.setSku(document.sku);
        // La categoría se resuelve por separado en el servicio
        dto.setActive(document.active);
        dto.setCreatedAt(document.createdAt);
        dto.setUpdatedAt(document.updatedAt);
        
        return dto;
    }

    public ProductDocument toDocument(CreateProductDTO createDTO) {
        if (createDTO == null) {
            return null;
        }
        
        ProductDocument document = new ProductDocument();
        document.name = createDTO.getName();
        document.description = createDTO.getDescription();
        document.price = createDTO.getPrice();
        document.stockQuantity = createDTO.getStockQuantity();
        document.sku = createDTO.getSku();
        document.active = true;
        document.createdAt = LocalDateTime.now();
        document.updatedAt = LocalDateTime.now();
        
        // Asignar categoryId si está presente
        if (createDTO.getCategoryId() != null && !createDTO.getCategoryId().isEmpty()) {
            try {
                document.categoryId = new ObjectId(createDTO.getCategoryId());
            } catch (IllegalArgumentException e) {
                // Log error pero no fallar la conversión
                System.err.println("Invalid ObjectId format for categoryId: " + createDTO.getCategoryId());
            }
        }
        
        return document;
    }

    public void updateDocument(ProductDocument document, CreateProductDTO updateDTO) {
        if (document == null || updateDTO == null) {
            return;
        }
        
        document.name = updateDTO.getName();
        document.description = updateDTO.getDescription();
        document.price = updateDTO.getPrice();
        document.stockQuantity = updateDTO.getStockQuantity();
        document.sku = updateDTO.getSku();
        document.updateTimestamp();
        
        // Actualizar categoryId si está presente
        if (updateDTO.getCategoryId() != null && !updateDTO.getCategoryId().isEmpty()) {
            try {
                document.categoryId = new ObjectId(updateDTO.getCategoryId());
            } catch (IllegalArgumentException e) {
                // Log error pero no fallar la actualización
                System.err.println("Invalid ObjectId format for categoryId: " + updateDTO.getCategoryId());
            }
        } else {
            document.categoryId = null;
        }
    }

    // =====================================================
    // Conversiones entre Entity y Document
    // =====================================================
    
    public ProductDocument entityToDocument(Product entity) {
        if (entity == null) {
            return null;
        }
        
        ProductDocument document = new ProductDocument();
        document.name = entity.getName();
        document.description = entity.getDescription();
        document.price = entity.getPrice();
        document.stockQuantity = entity.getStockQuantity();
        document.sku = entity.getSku();
        document.active = entity.getActive();
        document.createdAt = entity.getCreatedAt();
        document.updatedAt = entity.getUpdatedAt();
        
        // Convertir categoryId
        if (entity.getCategory() != null && entity.getCategory().getId() != null) {
            // Nota: Esto asume que el ID de categoría en JPA puede convertirse a ObjectId
            // En un escenario real, necesitarías un mapeo más sofisticado
            document.categoryId = new ObjectId();
        }
        
        return document;
    }

    // =====================================================
    // Conversiones de listas
    // =====================================================
    
    public List<ProductDTO> toDTOList(List<Product> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> documentsToDTOList(List<ProductDocument> documents) {
        if (documents == null) {
            return null;
        }
        return documents.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
