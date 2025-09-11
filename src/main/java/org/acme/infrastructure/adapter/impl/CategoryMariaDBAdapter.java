package org.acme.infrastructure.adapter.impl;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;
import org.acme.application.mapper.CategoryMapper;
import org.acme.domain.entity.Category;
import org.acme.infrastructure.adapter.CategoryDataAdapter;
import org.acme.infrastructure.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de datos para Category usando MariaDB
 * Implementa la interfaz CategoryDataAdapter para MariaDB
 */
@ApplicationScoped
@IfBuildProfile("mariadb")
public class CategoryMariaDBAdapter implements CategoryDataAdapter {

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryDTO create(CreateCategoryDTO createCategoryDTO) {
        if (categoryRepository.findByName(createCategoryDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Category with name '" + createCategoryDTO.getName() + "' already exists");
        }

        Category category = categoryMapper.toEntity(createCategoryDTO);
        categoryRepository.persist(category);
        return categoryMapper.toDTO(category);
    }

    @Override
    public Optional<CategoryDTO> findById(String id) {
        try {
            Long longId = Long.parseLong(id);
            return categoryRepository.findByIdOptional(longId)
                    .map(categoryMapper::toDTO);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<CategoryDTO> findAll(Page page) {
        List<Category> categories = categoryRepository.findAllPaged(page, 
                io.quarkus.panache.common.Sort.by("name"));
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public List<CategoryDTO> findActive() {
        List<Category> categories = categoryRepository.findActive();
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public List<CategoryDTO> findActive(Page page) {
        List<Category> categories = categoryRepository.findActive(page);
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment) {
        List<Category> categories = categoryRepository.findByNameContaining(nameFragment);
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment, Page page) {
        List<Category> categories = categoryRepository.findByNameContaining(nameFragment, page);
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public List<CategoryDTO> findWithFilters(String nameFilter, Boolean activeFilter, Page page) {
        List<Category> categories = categoryRepository.findWithFilters(nameFilter, activeFilter, page);
        return categoryMapper.toDTOList(categories);
    }

    @Override
    public long countWithFilters(String nameFilter, Boolean activeFilter) {
        return categoryRepository.countWithFilters(nameFilter, activeFilter);
    }

    @Override
    @Transactional
    public Optional<CategoryDTO> update(String id, CreateCategoryDTO updateCategoryDTO) {
        try {
            Long longId = Long.parseLong(id);
            Optional<Category> categoryOpt = categoryRepository.findByIdOptional(longId);
            
            if (categoryOpt.isEmpty()) {
                return Optional.empty();
            }

            Category category = categoryOpt.get();

            if (categoryRepository.existsByNameAndNotId(updateCategoryDTO.getName(), longId)) {
                throw new IllegalArgumentException("Category with name '" + updateCategoryDTO.getName() + "' already exists");
            }

            categoryMapper.updateEntity(category, updateCategoryDTO);
            categoryRepository.persist(category);
            
            return Optional.of(categoryMapper.toDTO(category));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public boolean activate(String id) {
        try {
            Long longId = Long.parseLong(id);
            if (categoryRepository.findByIdOptional(longId).isPresent()) {
                categoryRepository.activate(longId);
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deactivate(String id) {
        try {
            Long longId = Long.parseLong(id);
            if (categoryRepository.findByIdOptional(longId).isPresent()) {
                categoryRepository.deactivate(longId);
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    @Transactional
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
            Long longId = excludeId != null ? Long.parseLong(excludeId) : null;
            return categoryRepository.existsByNameAndNotId(name, longId);
        } catch (NumberFormatException e) {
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
