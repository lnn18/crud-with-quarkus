package org.acme.application.service.impl;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;
import org.acme.application.service.CategoryService;
import org.acme.infrastructure.adapter.CategoryDataAdapter;

import java.util.List;
import java.util.Optional;

/**
 * Implementación única del servicio Category
 * Funciona con MariaDB y MongoDB usando el patrón Adapter
 * 
 * Decisiones técnicas:
 * - Una sola implementación para ambas bases de datos
 * - Delega toda la lógica de persistencia al adaptador
 * - El adaptador correcto se inyecta automáticamente según el profile
 * - Cambio de BD transparente solo modificando configuración
 */
@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

    @Inject
    CategoryDataAdapter dataAdapter;

    @Override
    public CategoryDTO create(CreateCategoryDTO createCategoryDTO) {
        return dataAdapter.create(createCategoryDTO);
    }

    @Override
    public Optional<CategoryDTO> findById(String id) {
        return dataAdapter.findById(id);
    }

    @Override
    public List<CategoryDTO> findAll(Page page) {
        return dataAdapter.findAll(page);
    }

    @Override
    public List<CategoryDTO> findActive() {
        return dataAdapter.findActive();
    }

    @Override
    public List<CategoryDTO> findActive(Page page) {
        return dataAdapter.findActive(page);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment) {
        return dataAdapter.findByNameContaining(nameFragment);
    }

    @Override
    public List<CategoryDTO> findByNameContaining(String nameFragment, Page page) {
        return dataAdapter.findByNameContaining(nameFragment, page);
    }

    @Override
    public List<CategoryDTO> findWithFilters(String nameFilter, Boolean activeFilter, Page page) {
        return dataAdapter.findWithFilters(nameFilter, activeFilter, page);
    }

    @Override
    public long countWithFilters(String nameFilter, Boolean activeFilter) {
        return dataAdapter.countWithFilters(nameFilter, activeFilter);
    }

    @Override
    public Optional<CategoryDTO> update(String id, CreateCategoryDTO updateCategoryDTO) {
        return dataAdapter.update(id, updateCategoryDTO);
    }

    @Override
    public boolean activate(String id) {
        return dataAdapter.activate(id);
    }

    @Override
    public boolean deactivate(String id) {
        return dataAdapter.deactivate(id);
    }

    @Override
    public boolean delete(String id) {
        return dataAdapter.delete(id);
    }

    @Override
    public boolean existsByName(String name) {
        return dataAdapter.existsByName(name);
    }

    @Override
    public boolean existsByNameAndNotId(String name, String excludeId) {
        return dataAdapter.existsByNameAndNotId(name, excludeId);
    }

    @Override
    public long countActive() {
        return dataAdapter.countActive();
    }

    @Override
    public long count() {
        return dataAdapter.count();
    }
}
