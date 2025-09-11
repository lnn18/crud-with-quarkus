package org.acme.infrastructure.repository;

import io.quarkus.mongodb.panache.PanacheMongoRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.domain.document.CategoryDocument;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para CategoryDocument (MongoDB)
 * Extiende PanacheMongoRepository para operaciones CRUD simplificadas
 * 
 * Decisiones técnicas:
 * - Uso de Panache MongoDB para reducir boilerplate
 * - Consultas con sintaxis MongoDB nativa
 * - Soporte para paginación y ordenamiento
 * - Manejo de ObjectId para identificadores
 */
@ApplicationScoped
public class CategoryDocumentRepository implements PanacheMongoRepository<CategoryDocument> {

    /**
     * Buscar categoría por nombre (case-insensitive)
     */
    public Optional<CategoryDocument> findByName(String name) {
        return find("name", name).firstResultOptional();
    }

    /**
     * Buscar categorías activas
     */
    public List<CategoryDocument> findActive() {
        return find("active", true, Sort.by("name")).list();
    }

    /**
     * Buscar categorías activas con paginación
     */
    public List<CategoryDocument> findActive(Page page) {
        return find("active", true, Sort.by("name")).page(page).list();
    }

    /**
     * Buscar categorías por estado
     */
    public List<CategoryDocument> findByActiveStatus(boolean active) {
        return find("active", active, Sort.by("name")).list();
    }

    /**
     * Buscar categorías por nombre parcial (case-insensitive)
     */
    public List<CategoryDocument> findByNameContaining(String nameFragment) {
        return find("{'name': {'$regex': ?1, '$options': 'i'}}", 
                   Sort.by("name"), nameFragment).list();
    }

    /**
     * Buscar categorías por nombre parcial con paginación
     */
    public List<CategoryDocument> findByNameContaining(String nameFragment, Page page) {
        return find("{'name': {'$regex': ?1, '$options': 'i'}}", 
                   Sort.by("name"), nameFragment).page(page).list();
    }

    /**
     * Contar categorías activas
     */
    public long countActive() {
        return count("active", true);
    }

    /**
     * Verificar si existe una categoría con el nombre dado (excluyendo un ID específico)
     */
    public boolean existsByNameAndNotId(String name, ObjectId excludeId) {
        if (excludeId == null) {
            return count("name", name) > 0;
        }
        return count("{'name': ?1, '_id': {'$ne': ?2}}", name, excludeId) > 0;
    }

    /**
     * Buscar por ObjectId string
     */
    public Optional<CategoryDocument> findByIdString(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            return findByIdOptional(objectId);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Activar categoría
     */
    public void activate(ObjectId id) {
        update("{'$set': {'active': true, 'updatedAt': ?1}}", 
               java.time.LocalDateTime.now())
               .where("_id", id);
    }

    /**
     * Desactivar categoría
     */
    public void deactivate(ObjectId id) {
        update("{'$set': {'active': false, 'updatedAt': ?1}}", 
               java.time.LocalDateTime.now())
               .where("_id", id);
    }

    /**
     * Obtener todas las categorías con paginación y ordenamiento
     */
    public List<CategoryDocument> findAllPaged(Page page, Sort sort) {
        return findAll(sort).page(page).list();
    }

    /**
     * Buscar categorías con filtros múltiples
     */
    public List<CategoryDocument> findWithFilters(String nameFilter, Boolean activeFilter, Page page) {
        StringBuilder query = new StringBuilder("{");
        boolean hasConditions = false;

        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append("'name': {'$regex': '").append(nameFilter.trim()).append("', '$options': 'i'}");
            hasConditions = true;
        }

        if (activeFilter != null) {
            if (hasConditions) {
                query.append(", ");
            }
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
     * Contar categorías con filtros
     */
    public long countWithFilters(String nameFilter, Boolean activeFilter) {
        StringBuilder query = new StringBuilder("{");
        boolean hasConditions = false;

        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            query.append("'name': {'$regex': '").append(nameFilter.trim()).append("', '$options': 'i'}");
            hasConditions = true;
        }

        if (activeFilter != null) {
            if (hasConditions) {
                query.append(", ");
            }
            query.append("'active': ").append(activeFilter);
            hasConditions = true;
        }

        query.append("}");

        if (!hasConditions) {
            return count();
        }

        return count(query.toString());
    }

    /**
     * Eliminar categorías inactivas (soft delete cleanup)
     */
    public long deleteInactive() {
        return delete("active", false);
    }
}
