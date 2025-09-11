package org.acme.infrastructure.repository;

import io.quarkus.mongodb.panache.PanacheMongoRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.domain.document.ProductDocument;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para ProductDocument (MongoDB)
 * Extiende PanacheMongoRepository para operaciones CRUD simplificadas
 * 
 * Decisiones técnicas:
 * - Uso de Panache MongoDB para reducir boilerplate
 * - Consultas con sintaxis MongoDB nativa
 * - Soporte para filtros complejos y paginación
 * - Manejo de ObjectId para referencias
 */
@ApplicationScoped
public class ProductDocumentRepository implements PanacheMongoRepository<ProductDocument> {

    /**
     * Buscar producto por SKU
     */
    public Optional<ProductDocument> findBySku(String sku) {
        return find("sku", sku).firstResultOptional();
    }

    /**
     * Buscar productos activos
     */
    public List<ProductDocument> findActive() {
        return find("active", true, Sort.by("name")).list();
    }

    /**
     * Buscar productos activos con paginación
     */
    public List<ProductDocument> findActive(Page page) {
        return find("active", true, Sort.by("name")).page(page).list();
    }

    /**
     * Buscar productos por categoría
     */
    public List<ProductDocument> findByCategory(ObjectId categoryId) {
        return find("{'categoryId': ?1, 'active': true}", Sort.by("name"), categoryId).list();
    }

    /**
     * Buscar productos por categoría con paginación
     */
    public List<ProductDocument> findByCategory(ObjectId categoryId, Page page) {
        return find("{'categoryId': ?1, 'active': true}", Sort.by("name"), categoryId)
                .page(page).list();
    }

    /**
     * Buscar productos por categoría usando string ID
     */
    public List<ProductDocument> findByCategoryId(String categoryId) {
        try {
            ObjectId objectId = new ObjectId(categoryId);
            return findByCategory(objectId);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    /**
     * Buscar productos por nombre parcial (case-insensitive)
     */
    public List<ProductDocument> findByNameContaining(String nameFragment) {
        return find("{'name': {'$regex': ?1, '$options': 'i'}, 'active': true}", 
                   Sort.by("name"), nameFragment).list();
    }

    /**
     * Buscar productos por nombre parcial con paginación
     */
    public List<ProductDocument> findByNameContaining(String nameFragment, Page page) {
        return find("{'name': {'$regex': ?1, '$options': 'i'}, 'active': true}", 
                   Sort.by("name"), nameFragment).page(page).list();
    }

    /**
     * Buscar productos en stock
     */
    public List<ProductDocument> findInStock() {
        return find("{'stockQuantity': {'$gt': 0}, 'active': true}", Sort.by("name")).list();
    }

    /**
     * Buscar productos sin stock
     */
    public List<ProductDocument> findOutOfStock() {
        return find("{'stockQuantity': 0, 'active': true}", Sort.by("name")).list();
    }

    /**
     * Buscar productos por rango de precios
     */
    public List<ProductDocument> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return find("{'price': {'$gte': ?1, '$lte': ?2}, 'active': true}", 
                   Sort.by("price"), minPrice, maxPrice).list();
    }

    /**
     * Buscar productos por rango de precios con paginación
     */
    public List<ProductDocument> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page) {
        return find("{'price': {'$gte': ?1, '$lte': ?2}, 'active': true}", 
                   Sort.by("price"), minPrice, maxPrice).page(page).list();
    }

    /**
     * Buscar por ObjectId string
     */
    public Optional<ProductDocument> findByIdString(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            return findByIdOptional(objectId);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Verificar si existe un producto con el SKU dado (excluyendo un ID específico)
     */
    public boolean existsBySkuAndNotId(String sku, ObjectId excludeId) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        if (excludeId == null) {
            return count("sku", sku) > 0;
        }
        return count("{'sku': ?1, '_id': {'$ne': ?2}}", sku, excludeId) > 0;
    }

    /**
     * Contar productos activos
     */
    public long countActive() {
        return count("active", true);
    }

    /**
     * Contar productos por categoría
     */
    public long countByCategory(ObjectId categoryId) {
        return count("{'categoryId': ?1, 'active': true}", categoryId);
    }

    /**
     * Activar producto
     */
    public void activate(ObjectId id) {
        update("{'$set': {'active': true, 'updatedAt': ?1}}", 
               java.time.LocalDateTime.now())
               .where("_id", id);
    }

    /**
     * Desactivar producto
     */
    public void deactivate(ObjectId id) {
        update("{'$set': {'active': false, 'updatedAt': ?1}}", 
               java.time.LocalDateTime.now())
               .where("_id", id);
    }

    /**
     * Buscar productos con filtros múltiples
     */
    public List<ProductDocument> findWithFilters(String nameFilter, String categoryId, 
                                               BigDecimal minPrice, BigDecimal maxPrice, 
                                               Boolean inStock, Boolean activeFilter, Page page) {
        StringBuilder query = new StringBuilder("{");
        boolean hasConditions = false;

        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append("'name': {'$regex': '").append(nameFilter.trim()).append("', '$options': 'i'}");
            hasConditions = true;
        }

        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                ObjectId catId = new ObjectId(categoryId);
                if (hasConditions) query.append(", ");
                query.append("'categoryId': ObjectId('").append(categoryId).append("')");
                hasConditions = true;
            } catch (IllegalArgumentException e) {
                // Ignorar categoryId inválido
            }
        }

        if (minPrice != null) {
            if (hasConditions) query.append(", ");
            query.append("'price': {'$gte': ").append(minPrice);
            if (maxPrice != null) {
                query.append(", '$lte': ").append(maxPrice);
            }
            query.append("}");
            hasConditions = true;
        } else if (maxPrice != null) {
            if (hasConditions) query.append(", ");
            query.append("'price': {'$lte': ").append(maxPrice).append("}");
            hasConditions = true;
        }

        if (inStock != null) {
            if (hasConditions) query.append(", ");
            if (inStock) {
                query.append("'stockQuantity': {'$gt': 0}");
            } else {
                query.append("'stockQuantity': 0");
            }
            hasConditions = true;
        }

        if (activeFilter != null) {
            if (hasConditions) query.append(", ");
            query.append("'active': ").append(activeFilter);
            hasConditions = true;
        }

        query.append("}");

        if (!hasConditions) {
            return findAll(Sort.by("name")).page(page).list();
        }

        return find(query.toString(), Sort.by("name")).page(page).list();
    }

    /**
     * Contar productos con filtros
     */
    public long countWithFilters(String nameFilter, String categoryId, 
                               BigDecimal minPrice, BigDecimal maxPrice, 
                               Boolean inStock, Boolean activeFilter) {
        StringBuilder query = new StringBuilder("{");
        boolean hasConditions = false;

        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append("'name': {'$regex': '").append(nameFilter.trim()).append("', '$options': 'i'}");
            hasConditions = true;
        }

        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                ObjectId catId = new ObjectId(categoryId);
                if (hasConditions) query.append(", ");
                query.append("'categoryId': ObjectId('").append(categoryId).append("')");
                hasConditions = true;
            } catch (IllegalArgumentException e) {
                // Ignorar categoryId inválido
            }
        }

        if (minPrice != null) {
            if (hasConditions) query.append(", ");
            query.append("'price': {'$gte': ").append(minPrice);
            if (maxPrice != null) {
                query.append(", '$lte': ").append(maxPrice);
            }
            query.append("}");
            hasConditions = true;
        } else if (maxPrice != null) {
            if (hasConditions) query.append(", ");
            query.append("'price': {'$lte': ").append(maxPrice).append("}");
            hasConditions = true;
        }

        if (inStock != null) {
            if (hasConditions) query.append(", ");
            if (inStock) {
                query.append("'stockQuantity': {'$gt': 0}");
            } else {
                query.append("'stockQuantity': 0");
            }
            hasConditions = true;
        }

        if (activeFilter != null) {
            if (hasConditions) query.append(", ");
            query.append("'active': ").append(activeFilter);
            hasConditions = true;
        }

        query.append("}");

        if (!hasConditions) {
            return count();
        }

        return count(query.toString());
    }
}
