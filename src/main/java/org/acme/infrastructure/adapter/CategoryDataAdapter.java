package org.acme.infrastructure.adapter;

import io.quarkus.panache.common.Page;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador para operaciones de datos de Category
 * Abstrae las diferencias entre MariaDB y MongoDB
 * 
 * Decisiones técnicas:
 * - Interfaz única para ambas implementaciones
 * - Métodos que retornan DTOs directamente
 * - Abstracción completa de la tecnología de persistencia
 */
public interface CategoryDataAdapter {

    CategoryDTO create(CreateCategoryDTO createCategoryDTO);

    Optional<CategoryDTO> findById(String id);

    List<CategoryDTO> findAll(Page page);

    List<CategoryDTO> findActive();

    List<CategoryDTO> findActive(Page page);

    List<CategoryDTO> findByNameContaining(String nameFragment);

    List<CategoryDTO> findByNameContaining(String nameFragment, Page page);

    List<CategoryDTO> findWithFilters(String nameFilter, Boolean activeFilter, Page page);

    long countWithFilters(String nameFilter, Boolean activeFilter);

    Optional<CategoryDTO> update(String id, CreateCategoryDTO updateCategoryDTO);

    boolean activate(String id);

    boolean deactivate(String id);

    boolean delete(String id);

    boolean existsByName(String name);

    boolean existsByNameAndNotId(String name, String excludeId);

    long countActive();

    long count();
}
