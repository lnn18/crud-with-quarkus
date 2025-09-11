package org.acme.infrastructure.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.domain.entity.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para Product (MariaDB)
 * Extiende PanacheRepository para operaciones CRUD simplificadas
 * 
 * Decisiones técnicas:
 * - Uso de Panache para reducir boilerplate
 * - Consultas optimizadas con JOIN FETCH para categorías
 * - Soporte para filtros múltiples y paginación
 * - Métodos específicos para gestión de stock
 */
@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {

    /**
     * Buscar producto por SKU
     */
    public Optional<Product> findBySku(String sku) {
        return find("sku = ?1", sku).firstResultOptional();
    }

    /**
     * Buscar productos activos
     */
    public List<Product> findActive() {
        return find("active = true", Sort.by("name")).list();
    }

    /**
     * Buscar productos activos con paginación
     */
    public List<Product> findActive(Page page) {
        return find("active = true", Sort.by("name")).page(page).list();
    }

    /**
     * Buscar productos por categoría
     */
    public List<Product> findByCategory(Long categoryId) {
        return find("category.id = ?1 AND active = true", Sort.by("name"), categoryId).list();
    }

    /**
     * Buscar productos por categoría con paginación
     */
    public List<Product> findByCategory(Long categoryId, Page page) {
        return find("category.id = ?1 AND active = true", Sort.by("name"), categoryId)
                .page(page).list();
    }

    /**
     * Buscar productos por nombre parcial (case-insensitive)
     */
    public List<Product> findByNameContaining(String nameFragment) {
        return find("LOWER(name) LIKE LOWER(?1) AND active = true", 
                   Sort.by("name"), "%" + nameFragment + "%").list();
    }

    /**
     * Buscar productos por nombre parcial con paginación
     */
    public List<Product> findByNameContaining(String nameFragment, Page page) {
        return find("LOWER(name) LIKE LOWER(?1) AND active = true", 
                   Sort.by("name"), "%" + nameFragment + "%").page(page).list();
    }

    /**
     * Buscar productos en stock
     */
    public List<Product> findInStock() {
        return find("stockQuantity > 0 AND active = true", Sort.by("name")).list();
    }

    /**
     * Buscar productos sin stock
     */
    public List<Product> findOutOfStock() {
        return find("stockQuantity = 0 AND active = true", Sort.by("name")).list();
    }

    /**
     * Buscar productos por rango de precios
     */
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return find("price >= ?1 AND price <= ?2 AND active = true", 
                   Sort.by("price"), minPrice, maxPrice).list();
    }

    /**
     * Buscar productos por rango de precios con paginación
     */
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page) {
        return find("price >= ?1 AND price <= ?2 AND active = true", 
                   Sort.by("price"), minPrice, maxPrice).page(page).list();
    }

    /**
     * Verificar si existe un producto con el SKU dado (excluyendo un ID específico)
     */
    public boolean existsBySkuAndNotId(String sku, Long excludeId) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        if (excludeId == null) {
            return find("sku = ?1", sku).count() > 0;
        }
        return find("sku = ?1 AND id != ?2", sku, excludeId).count() > 0;
    }

    /**
     * Contar productos activos
     */
    public long countActive() {
        return count("active = true");
    }

    /**
     * Contar productos por categoría
     */
    public long countByCategory(Long categoryId) {
        return count("category.id = ?1 AND active = true", categoryId);
    }

    /**
     * Activar producto
     */
    public void activate(Long id) {
        update("active = true WHERE id = ?1", id);
    }

    /**
     * Desactivar producto
     */
    public void deactivate(Long id) {
        update("active = false WHERE id = ?1", id);
    }

    /**
     * Buscar productos con filtros múltiples
     */
    public List<Product> findWithFilters(String nameFilter, Long categoryId, 
                                       BigDecimal minPrice, BigDecimal maxPrice, 
                                       Boolean inStock, Boolean activeFilter, Page page) {
        StringBuilder query = new StringBuilder("1=1");
        
        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append(" AND LOWER(name) LIKE LOWER('%").append(nameFilter.trim()).append("%')");
        }
        
        if (categoryId != null) {
            query.append(" AND category.id = ").append(categoryId);
        }
        
        if (minPrice != null) {
            query.append(" AND price >= ").append(minPrice);
        }
        
        if (maxPrice != null) {
            query.append(" AND price <= ").append(maxPrice);
        }
        
        if (inStock != null) {
            if (inStock) {
                query.append(" AND stockQuantity > 0");
            } else {
                query.append(" AND stockQuantity = 0");
            }
        }
        
        if (activeFilter != null) {
            query.append(" AND active = ").append(activeFilter);
        }
        
        return find(query.toString(), Sort.by("name")).page(page).list();
    }

    /**
     * Contar productos con filtros
     */
    public long countWithFilters(String nameFilter, Long categoryId, 
                               BigDecimal minPrice, BigDecimal maxPrice, 
                               Boolean inStock, Boolean activeFilter) {
        StringBuilder query = new StringBuilder("1=1");
        
        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append(" AND LOWER(name) LIKE LOWER('%").append(nameFilter.trim()).append("%')");
        }
        
        if (categoryId != null) {
            query.append(" AND category.id = ").append(categoryId);
        }
        
        if (minPrice != null) {
            query.append(" AND price >= ").append(minPrice);
        }
        
        if (maxPrice != null) {
            query.append(" AND price <= ").append(maxPrice);
        }
        
        if (inStock != null) {
            if (inStock) {
                query.append(" AND stockQuantity > 0");
            } else {
                query.append(" AND stockQuantity = 0");
            }
        }
        
        if (activeFilter != null) {
            query.append(" AND active = ").append(activeFilter);
        }
        
        return count(query.toString());
    }

    /**
     * Obtener productos con categorías (JOIN FETCH)
     */
    public List<Product> findAllWithCategories(Page page) {
        return find("SELECT p FROM Product p LEFT JOIN FETCH p.category", Sort.by("p.name"))
                .page(page).list();
    }
}
