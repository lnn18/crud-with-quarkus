package org.acme.application.service;

import io.quarkus.panache.common.Page;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio Product
 * Define las operaciones de negocio para productos
 * 
 * Decisiones técnicas:
 * - Interfaz para abstraer la implementación específica de BD
 * - Operaciones CRUD completas con relaciones
 * - Soporte para filtros complejos y paginación
 * - Métodos específicos para gestión de stock
 */
public interface ProductService {

    /**
     * Crear un nuevo producto
     */
    ProductDTO create(CreateProductDTO createProductDTO);

    /**
     * Obtener producto por ID
     */
    Optional<ProductDTO> findById(String id);

    /**
     * Obtener producto por SKU
     */
    Optional<ProductDTO> findBySku(String sku);

    /**
     * Obtener todos los productos con paginación
     */
    List<ProductDTO> findAll(Page page);

    /**
     * Obtener productos activos
     */
    List<ProductDTO> findActive();

    /**
     * Obtener productos activos con paginación
     */
    List<ProductDTO> findActive(Page page);

    /**
     * Buscar productos por categoría
     */
    List<ProductDTO> findByCategory(String categoryId);

    /**
     * Buscar productos por categoría con paginación
     */
    List<ProductDTO> findByCategory(String categoryId, Page page);

    /**
     * Buscar productos por nombre parcial
     */
    List<ProductDTO> findByNameContaining(String nameFragment);

    /**
     * Buscar productos por nombre parcial con paginación
     */
    List<ProductDTO> findByNameContaining(String nameFragment, Page page);

    /**
     * Buscar productos en stock
     */
    List<ProductDTO> findInStock();

    /**
     * Buscar productos sin stock
     */
    List<ProductDTO> findOutOfStock();

    /**
     * Buscar productos por rango de precios
     */
    List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Buscar productos por rango de precios con paginación
     */
    List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page);

    /**
     * Buscar productos con filtros múltiples
     */
    List<ProductDTO> findWithFilters(String nameFilter, String categoryId, 
                                   BigDecimal minPrice, BigDecimal maxPrice, 
                                   Boolean inStock, Boolean activeFilter, Page page);

    /**
     * Contar productos con filtros
     */
    long countWithFilters(String nameFilter, String categoryId, 
                        BigDecimal minPrice, BigDecimal maxPrice, 
                        Boolean inStock, Boolean activeFilter);

    /**
     * Actualizar producto
     */
    Optional<ProductDTO> update(String id, CreateProductDTO updateProductDTO);

    /**
     * Activar producto
     */
    boolean activate(String id);

    /**
     * Desactivar producto
     */
    boolean deactivate(String id);

    /**
     * Eliminar producto (soft delete)
     */
    boolean delete(String id);

    /**
     * Agregar stock a un producto
     */
    Optional<ProductDTO> addStock(String id, Integer quantity);

    /**
     * Reducir stock de un producto
     */
    Optional<ProductDTO> reduceStock(String id, Integer quantity);

    /**
     * Verificar si existe un producto con el SKU dado
     */
    boolean existsBySku(String sku);

    /**
     * Verificar si existe un producto con el SKU dado (excluyendo un ID)
     */
    boolean existsBySkuAndNotId(String sku, String excludeId);

    /**
     * Contar productos activos
     */
    long countActive();

    /**
     * Contar productos por categoría
     */
    long countByCategory(String categoryId);

    /**
     * Contar total de productos
     */
    long count();
}
