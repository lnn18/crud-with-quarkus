package org.acme.application.service.impl;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;
import org.acme.application.service.ProductService;
import org.acme.infrastructure.adapter.ProductDataAdapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Implementación única del servicio Product
 * Funciona con MariaDB y MongoDB usando el patrón Adapter
 * 
 * Decisiones técnicas:
 * - Una sola implementación para ambas bases de datos
 * - Delega toda la lógica de persistencia al adaptador
 * - El adaptador correcto se inyecta automáticamente según el profile
 * - Cambio de BD transparente solo modificando configuración
 */
@ApplicationScoped
public class ProductServiceImpl implements ProductService {

    @Inject
    ProductDataAdapter dataAdapter;

    @Override
    public ProductDTO create(CreateProductDTO createProductDTO) {
        return dataAdapter.create(createProductDTO);
    }

    @Override
    public Optional<ProductDTO> findById(String id) {
        return dataAdapter.findById(id);
    }

    @Override
    public Optional<ProductDTO> findBySku(String sku) {
        return dataAdapter.findBySku(sku);
    }

    @Override
    public List<ProductDTO> findAll(Page page) {
        return dataAdapter.findAll(page);
    }

    @Override
    public List<ProductDTO> findActive() {
        return dataAdapter.findActive();
    }

    @Override
    public List<ProductDTO> findActive(Page page) {
        return dataAdapter.findActive(page);
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId) {
        return dataAdapter.findByCategory(categoryId);
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId, Page page) {
        return dataAdapter.findByCategory(categoryId, page);
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment) {
        return dataAdapter.findByNameContaining(nameFragment);
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment, Page page) {
        return dataAdapter.findByNameContaining(nameFragment, page);
    }

    @Override
    public List<ProductDTO> findInStock() {
        return dataAdapter.findInStock();
    }

    @Override
    public List<ProductDTO> findOutOfStock() {
        return dataAdapter.findOutOfStock();
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return dataAdapter.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page) {
        return dataAdapter.findByPriceRange(minPrice, maxPrice, page);
    }

    @Override
    public List<ProductDTO> findWithFilters(String nameFilter, String categoryId, 
                                          BigDecimal minPrice, BigDecimal maxPrice, 
                                          Boolean inStock, Boolean activeFilter, Page page) {
        return dataAdapter.findWithFilters(nameFilter, categoryId, minPrice, maxPrice, 
                inStock, activeFilter, page);
    }

    @Override
    public long countWithFilters(String nameFilter, String categoryId, 
                               BigDecimal minPrice, BigDecimal maxPrice, 
                               Boolean inStock, Boolean activeFilter) {
        return dataAdapter.countWithFilters(nameFilter, categoryId, minPrice, maxPrice, 
                inStock, activeFilter);
    }

    @Override
    public Optional<ProductDTO> update(String id, CreateProductDTO updateProductDTO) {
        return dataAdapter.update(id, updateProductDTO);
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
    public Optional<ProductDTO> addStock(String id, Integer quantity) {
        return dataAdapter.addStock(id, quantity);
    }

    @Override
    public Optional<ProductDTO> reduceStock(String id, Integer quantity) {
        return dataAdapter.reduceStock(id, quantity);
    }

    @Override
    public boolean existsBySku(String sku) {
        return dataAdapter.existsBySku(sku);
    }

    @Override
    public boolean existsBySkuAndNotId(String sku, String excludeId) {
        return dataAdapter.existsBySkuAndNotId(sku, excludeId);
    }

    @Override
    public long countActive() {
        return dataAdapter.countActive();
    }

    @Override
    public long countByCategory(String categoryId) {
        return dataAdapter.countByCategory(categoryId);
    }

    @Override
    public long count() {
        return dataAdapter.count();
    }
}
