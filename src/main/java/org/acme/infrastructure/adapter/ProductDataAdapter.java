package org.acme.infrastructure.adapter;

import io.quarkus.panache.common.Page;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador para operaciones de datos de Product
 * Abstrae las diferencias entre MariaDB y MongoDB
 * 
 * Decisiones técnicas:
 * - Interfaz única para ambas implementaciones
 * - Métodos que retornan DTOs directamente
 * - Abstracción completa de la tecnología de persistencia
 */
public interface ProductDataAdapter {

    ProductDTO create(CreateProductDTO createProductDTO);

    Optional<ProductDTO> findById(String id);

    Optional<ProductDTO> findBySku(String sku);

    List<ProductDTO> findAll(Page page);

    List<ProductDTO> findActive();

    List<ProductDTO> findActive(Page page);

    List<ProductDTO> findByCategory(String categoryId);

    List<ProductDTO> findByCategory(String categoryId, Page page);

    List<ProductDTO> findByNameContaining(String nameFragment);

    List<ProductDTO> findByNameContaining(String nameFragment, Page page);

    List<ProductDTO> findInStock();

    List<ProductDTO> findOutOfStock();

    List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page);

    List<ProductDTO> findWithFilters(String nameFilter, String categoryId, 
                                   BigDecimal minPrice, BigDecimal maxPrice, 
                                   Boolean inStock, Boolean activeFilter, Page page);

    long countWithFilters(String nameFilter, String categoryId, 
                        BigDecimal minPrice, BigDecimal maxPrice, 
                        Boolean inStock, Boolean activeFilter);

    Optional<ProductDTO> update(String id, CreateProductDTO updateProductDTO);

    boolean activate(String id);

    boolean deactivate(String id);

    boolean delete(String id);

    Optional<ProductDTO> addStock(String id, Integer quantity);

    Optional<ProductDTO> reduceStock(String id, Integer quantity);

    boolean existsBySku(String sku);

    boolean existsBySkuAndNotId(String sku, String excludeId);

    long countActive();

    long countByCategory(String categoryId);

    long count();
}
