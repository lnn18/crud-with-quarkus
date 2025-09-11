package org.acme.application.service;

import io.quarkus.panache.common.Page;
import org.acme.application.dto.CategoryDTO;
import org.acme.application.dto.CreateCategoryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio Category
 * Define las operaciones de negocio para categorías
 * 
 * Decisiones técnicas:
 * - Interfaz para abstraer la implementación específica de BD
 * - Operaciones CRUD completas
 * - Soporte para paginación y filtros
 * - Métodos de activación/desactivación
 */
public interface CategoryService {

    /**
     * Crear una nueva categoría
     */
    CategoryDTO create(CreateCategoryDTO createCategoryDTO);

    /**
     * Obtener categoría por ID
     */
    Optional<CategoryDTO> findById(String id);

    /**
     * Obtener todas las categorías con paginación
     */
    List<CategoryDTO> findAll(Page page);

    /**
     * Obtener categorías activas
     */
    List<CategoryDTO> findActive();

    /**
     * Obtener categorías activas con paginación
     */
    List<CategoryDTO> findActive(Page page);

    /**
     * Buscar categorías por nombre parcial
     */
    List<CategoryDTO> findByNameContaining(String nameFragment);

    /**
     * Buscar categorías por nombre parcial con paginación
     */
    List<CategoryDTO> findByNameContaining(String nameFragment, Page page);

    /**
     * Buscar categorías con filtros múltiples
     */
    List<CategoryDTO> findWithFilters(String nameFilter, Boolean activeFilter, Page page);

    /**
     * Contar categorías con filtros
     */
    long countWithFilters(String nameFilter, Boolean activeFilter);

    /**
     * Actualizar categoría
     */
    Optional<CategoryDTO> update(String id, CreateCategoryDTO updateCategoryDTO);

    /**
     * Activar categoría
     */
    boolean activate(String id);

    /**
     * Desactivar categoría
     */
    boolean deactivate(String id);

    /**
     * Eliminar categoría (soft delete)
     */
    boolean delete(String id);

    /**
     * Verificar si existe una categoría con el nombre dado
     */
    boolean existsByName(String name);

    /**
     * Verificar si existe una categoría con el nombre dado (excluyendo un ID)
     */
    boolean existsByNameAndNotId(String name, String excludeId);

    /**
     * Contar categorías activas
     */
    long countActive();

    /**
     * Contar total de categorías
     */
    long count();
}
