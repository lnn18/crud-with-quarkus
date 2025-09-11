package org.acme.application.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;
import org.acme.domain.document.CategoryDocument;
import org.acme.domain.entity.Category;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para Category
 * Convierte entre entidades, documentos y DTOs
 * 
 * Decisiones técnicas:
 * - Bean CDI para inyección de dependencias
 * - Métodos estáticos para conversiones simples
 * - Manejo de nulos para robustez
 * - Conversión bidireccional entre todas las representaciones
 */
@ApplicationScoped
public class CategoryMapper {

    // =====================================================
    // Conversiones desde JPA Entity
    // =====================================================
    
    public CategoryDTO toDTO(Category entity) {
        if (entity == null) {
            return null;
        }
        
        CategoryDTO dto = new CategoryDTO();
        dto.setId(entity.getId() != null ? entity.getId().toString() : null);
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setActive(entity.getActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        return dto;
    }

    public Category toEntity(CreateCategoryDTO createDTO) {
        if (createDTO == null) {
            return null;
        }
        
        Category entity = new Category();
        entity.setName(createDTO.getName());
        entity.setDescription(createDTO.getDescription());
        entity.setActive(true);
        
        return entity;
    }

    public void updateEntity(Category entity, CreateCategoryDTO updateDTO) {
        if (entity == null || updateDTO == null) {
            return;
        }
        
        entity.setName(updateDTO.getName());
        entity.setDescription(updateDTO.getDescription());
        // No actualizamos active aquí, se maneja por separado
    }

    // =====================================================
    // Conversiones desde MongoDB Document
    // =====================================================
    
    public CategoryDTO toDTO(CategoryDocument document) {
        if (document == null) {
            return null;
        }
        
        CategoryDTO dto = new CategoryDTO();
        dto.setId(document.getIdAsString());
        dto.setName(document.name);
        dto.setDescription(document.description);
        dto.setActive(document.active);
        dto.setCreatedAt(document.createdAt);
        dto.setUpdatedAt(document.updatedAt);
        
        return dto;
    }

    public CategoryDocument toDocument(CreateCategoryDTO createDTO) {
        if (createDTO == null) {
            return null;
        }
        
        CategoryDocument document = new CategoryDocument();
        document.name = createDTO.getName();
        document.description = createDTO.getDescription();
        document.active = true;
        document.createdAt = LocalDateTime.now();
        document.updatedAt = LocalDateTime.now();
        
        return document;
    }

    public void updateDocument(CategoryDocument document, CreateCategoryDTO updateDTO) {
        if (document == null || updateDTO == null) {
            return;
        }
        
        document.name = updateDTO.getName();
        document.description = updateDTO.getDescription();
        document.updateTimestamp();
    }

    // =====================================================
    // Conversiones entre Entity y Document
    // =====================================================
    
    public CategoryDocument entityToDocument(Category entity) {
        if (entity == null) {
            return null;
        }
        
        CategoryDocument document = new CategoryDocument();
        document.name = entity.getName();
        document.description = entity.getDescription();
        document.active = entity.getActive();
        document.createdAt = entity.getCreatedAt();
        document.updatedAt = entity.getUpdatedAt();
        
        return document;
    }

    public Category documentToEntity(CategoryDocument document) {
        if (document == null) {
            return null;
        }
        
        Category entity = new Category();
        entity.setName(document.name);
        entity.setDescription(document.description);
        entity.setActive(document.active);
        entity.setCreatedAt(document.createdAt);
        entity.setUpdatedAt(document.updatedAt);
        
        return entity;
    }

    // =====================================================
    // Conversiones de listas
    // =====================================================
    
    public List<CategoryDTO> toDTOList(List<Category> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<CategoryDTO> documentsToDTOList(List<CategoryDocument> documents) {
        if (documents == null) {
            return null;
        }
        return documents.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
