package org.acme.infrastructure.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.domain.entity.Category;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para Category (MariaDB)
 * Extiende PanacheRepository para operaciones CRUD simplificadas
 * 
 * Decisiones técnicas:
 * - Uso de Panache para reducir boilerplate
 * - Métodos de consulta personalizados
 * - Soporte para paginación y ordenamiento
 * - Consultas por nombre y estado activo
 */
@ApplicationScoped
public class CategoryRepository implements PanacheRepository<Category> {

    /**
     * Buscar categoría por nombre (case-insensitive)
     */
    public Optional<Category> findByName(String name) {
        return find("LOWER(name) = LOWER(?1)", name).firstResultOptional();
    }

    /**
     * Buscar categorías activas
     */
    public List<Category> findActive() {
        return find("active = true", Sort.by("name")).list();
    }

    /**
     * Buscar categorías activas con paginación
     */
    public List<Category> findActive(Page page) {
        return find("active = true", Sort.by("name")).page(page).list();
    }

    /**
     * Buscar categorías por estado
     */
    public List<Category> findByActiveStatus(boolean active) {
        return find("active = ?1", Sort.by("name"), active).list();
    }

    /**
     * Buscar categorías por nombre parcial (case-insensitive)
     */
    public List<Category> findByNameContaining(String nameFragment) {
        return find("LOWER(name) LIKE LOWER(?1)", Sort.by("name"), "%" + nameFragment + "%").list();
    }

    /**
     * Buscar categorías por nombre parcial con paginación
     */
    public List<Category> findByNameContaining(String nameFragment, Page page) {
        return find("LOWER(name) LIKE LOWER(?1)", Sort.by("name"), "%" + nameFragment + "%")
                .page(page).list();
    }

    /**
     * Contar categorías activas
     */
    public long countActive() {
        return count("active = true");
    }

    /**
     * Verificar si existe una categoría con el nombre dado (excluyendo un ID específico)
     */
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        if (excludeId == null) {
            return find("LOWER(name) = LOWER(?1)", name).count() > 0;
        }
        return find("LOWER(name) = LOWER(?1) AND id != ?2", name, excludeId).count() > 0;
    }

    /**
     * Activar categoría
     */
    public void activate(Long id) {
        update("active = true WHERE id = ?1", id);
    }

    /**
     * Desactivar categoría
     */
    public void deactivate(Long id) {
        update("active = false WHERE id = ?1", id);
    }

    /**
     * Obtener todas las categorías con paginación y ordenamiento
     */
    public List<Category> findAllPaged(Page page, Sort sort) {
        return findAll(sort).page(page).list();
    }

    /**
     * Buscar categorías con filtros múltiples
     */
    public List<Category> findWithFilters(String nameFilter, Boolean activeFilter, Page page) {
        StringBuilder query = new StringBuilder("1=1");
        
        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append(" AND LOWER(name) LIKE LOWER('%").append(nameFilter.trim()).append("%')");
        }
        
        if (activeFilter != null) {
            query.append(" AND active = ").append(activeFilter);
        }
        
        return find(query.toString(), Sort.by("name")).page(page).list();
    }

    /**
     * Contar categorías con filtros
     */
    public long countWithFilters(String nameFilter, Boolean activeFilter) {
        StringBuilder query = new StringBuilder("1=1");
        
        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append(" AND LOWER(name) LIKE LOWER('%").append(nameFilter.trim()).append("%')");
        }
        
        if (activeFilter != null) {
            query.append(" AND active = ").append(activeFilter);
        }
        
        return count(query.toString());
    }
}
