package org.acme.infrastructure.adapter.impl;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;
import org.acme.application.mapper.CategoryMapper;
import org.acme.domain.document.CategoryDocument;
import org.acme.infrastructure.adapter.CategoryDataAdapter;
import org.acme.infrastructure.repository.CategoryDocumentRepository;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de datos para Category usando MongoDB
 * Implementa la interfaz CategoryDataAdapter para MongoDB
 */
@ApplicationScoped
@IfBuildProfile("mongodb")
public class CategoryMongoDBAdapter implements CategoryDataAdapter {

    @Inject
    CategoryDocumentRepository categoryRepository;

    @Inject
    CategoryMapper categoryMapper;

    @Override
    public CategoryDTO create(CreateCategoryDTO createCategoryDTO) {
        if (categoryRepository.findByName(createCategoryDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Category with name '" + createCategoryDTO.getName() + "' already exists");
        }

        CategoryDocument document = categoryMapper.toDocument(createCategoryDTO);
        categoryRepository.persist(document);
        return categoryMapper.toDTO(document);
    }

    @Override
    public Optional<CategoryDTO> findById(String id) {
        return categoryRepository.findByIdString(id)
                .map(categoryMapper::toDTO);
    }

    @Override
    public List<CategoryDTO> findAll(Page page) {
        List<CategoryDocument> documents = categoryRepository.findAllPaged(page, 
                io.quarkus.panache.common.Sort.by("name"));
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public List<CategoryDTO> findActive() {
        List<CategoryDocument> documents = categoryRepository.findActive();
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public List<CategoryDTO> findActive(Page page) {
        List<CategoryDocument> documents = categoryRepository.findActive(page);
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment) {
        List<CategoryDocument> documents = categoryRepository.findByNameContaining(nameFragment);
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment, Page page) {
        List<CategoryDocument> documents = categoryRepository.findByNameContaining(nameFragment, page);
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public List<CategoryDTO> findWithFilters(String nameFilter, Boolean activeFilter, Page page) {
        List<CategoryDocument> documents = categoryRepository.findWithFilters(nameFilter, activeFilter, page);
        return categoryMapper.documentsToDTOList(documents);
    }

    @Override
    public long countWithFilters(String nameFilter, Boolean activeFilter) {
        return categoryRepository.countWithFilters(nameFilter, activeFilter);
    }

    @Override
    public Optional<CategoryDTO> update(String id, CreateCategoryDTO updateCategoryDTO) {
        Optional<CategoryDocument> documentOpt = categoryRepository.findByIdString(id);
        
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        CategoryDocument document = documentOpt.get();

        if (categoryRepository.existsByNameAndNotId(updateCategoryDTO.getName(), document.id)) {
            throw new IllegalArgumentException("Category with name '" + updateCategoryDTO.getName() + "' already exists");
        }

        categoryMapper.updateDocument(document, updateCategoryDTO);
        categoryRepository.update(document);
        
        return Optional.of(categoryMapper.toDTO(document));
    }

    @Override
    public boolean activate(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            if (categoryRepository.findByIdOptional(objectId).isPresent()) {
                categoryRepository.activate(objectId);
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public boolean deactivate(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            if (categoryRepository.findByIdOptional(objectId).isPresent()) {
                categoryRepository.deactivate(objectId);
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public boolean delete(String id) {
        return deactivate(id);
    }

    @Override
    public boolean existsByName(String name) {
        return categoryRepository.findByName(name).isPresent();
    }

    @Override
    public boolean existsByNameAndNotId(String name, String excludeId) {
        try {
            ObjectId objectId = excludeId != null ? new ObjectId(excludeId) : null;
            return categoryRepository.existsByNameAndNotId(name, objectId);
        } catch (IllegalArgumentException e) {
            return categoryRepository.existsByNameAndNotId(name, null);
        }
    }

    @Override
    public long countActive() {
        return categoryRepository.countActive();
    }

    @Override
    public long count() {
        return categoryRepository.count();
    }
}
