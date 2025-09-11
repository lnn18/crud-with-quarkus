package org.acme.infrastructure.adapter.impl;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;
import org.acme.application.mapper.ProductMapper;
import org.acme.domain.entity.Category;
import org.acme.domain.entity.Product;
import org.acme.infrastructure.adapter.ProductDataAdapter;
import org.acme.infrastructure.repository.CategoryRepository;
import org.acme.infrastructure.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de datos para Product usando MariaDB
 * Implementa la interfaz ProductDataAdapter para MariaDB
 */
@ApplicationScoped
@IfBuildProfile("mariadb")
public class ProductMariaDBAdapter implements ProductDataAdapter {

    @Inject
    ProductRepository productRepository;

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    ProductMapper productMapper;

    @Override
    @Transactional
    public ProductDTO create(CreateProductDTO createProductDTO) {
        if (createProductDTO.getSku() != null && 
            productRepository.findBySku(createProductDTO.getSku()).isPresent()) {
            throw new IllegalArgumentException("Product with SKU '" + createProductDTO.getSku() + "' already exists");
        }

        if (createProductDTO.getCategoryId() != null) {
            try {
                Long categoryId = Long.parseLong(createProductDTO.getCategoryId());
                Optional<Category> categoryOpt = categoryRepository.findByIdOptional(categoryId);
                if (categoryOpt.isEmpty()) {
                    throw new IllegalArgumentException("Category with ID '" + createProductDTO.getCategoryId() + "' not found");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid category ID format");
            }
        }

        Product product = productMapper.toEntity(createProductDTO);
        productRepository.persist(product);
        
        return productMapper.toDTO(product);
    }

    @Override
    public Optional<ProductDTO> findById(String id) {
        try {
            Long longId = Long.parseLong(id);
            return productRepository.findByIdOptional(longId)
                    .map(productMapper::toDTO);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ProductDTO> findBySku(String sku) {
        return productRepository.findBySku(sku)
                .map(productMapper::toDTO);
    }

    @Override
    public List<ProductDTO> findAll(Page page) {
        List<Product> products = productRepository.findAllWithCategories(page);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findActive() {
        List<Product> products = productRepository.findActive();
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findActive(Page page) {
        List<Product> products = productRepository.findActive(page);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId) {
        try {
            Long longCategoryId = Long.parseLong(categoryId);
            List<Product> products = productRepository.findByCategory(longCategoryId);
            return productMapper.toDTOList(products);
        } catch (NumberFormatException e) {
            return List.of();
        }
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId, Page page) {
        try {
            Long longCategoryId = Long.parseLong(categoryId);
            List<Product> products = productRepository.findByCategory(longCategoryId, page);
            return productMapper.toDTOList(products);
        } catch (NumberFormatException e) {
            return List.of();
        }
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment) {
        List<Product> products = productRepository.findByNameContaining(nameFragment);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment, Page page) {
        List<Product> products = productRepository.findByNameContaining(nameFragment, page);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findInStock() {
        List<Product> products = productRepository.findInStock();
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findOutOfStock() {
        List<Product> products = productRepository.findOutOfStock();
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products = productRepository.findByPriceRange(minPrice, maxPrice);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page) {
        List<Product> products = productRepository.findByPriceRange(minPrice, maxPrice, page);
        return productMapper.toDTOList(products);
    }

    @Override
    public List<ProductDTO> findWithFilters(String nameFilter, String categoryId,
                                          BigDecimal minPrice, BigDecimal maxPrice,
                                          Boolean inStock, Boolean activeFilter, Page page) {
        Long longCategoryId = null;
        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                longCategoryId = Long.parseLong(categoryId);
            } catch (NumberFormatException e) {
                // Invalid categoryId, treat as null
            }
        }
        List<Product> products = productRepository.findWithFilters(nameFilter, longCategoryId,
                minPrice, maxPrice, inStock, activeFilter, page);
        return productMapper.toDTOList(products);
    }

    @Override
    public long countWithFilters(String nameFilter, String categoryId,
                               BigDecimal minPrice, BigDecimal maxPrice,
                               Boolean inStock, Boolean activeFilter) {
        Long longCategoryId = null;
        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                longCategoryId = Long.parseLong(categoryId);
            } catch (NumberFormatException e) {
                // Invalid categoryId, treat as null
            }
        }
        return productRepository.countWithFilters(nameFilter, longCategoryId,
                minPrice, maxPrice, inStock, activeFilter);
    }

    @Override
    @Transactional
    public Optional<ProductDTO> update(String id, CreateProductDTO updateProductDTO) {
        try {
            Long longId = Long.parseLong(id);
            Optional<Product> productOpt = productRepository.findByIdOptional(longId);
            
            if (productOpt.isEmpty()) {
                return Optional.empty();
            }

            Product product = productOpt.get();

            if (updateProductDTO.getSku() != null && 
                productRepository.existsBySkuAndNotId(updateProductDTO.getSku(), longId)) {
                throw new IllegalArgumentException("Product with SKU '" + updateProductDTO.getSku() + "' already exists");
            }

            if (updateProductDTO.getCategoryId() != null) {
                Long categoryId = Long.parseLong(updateProductDTO.getCategoryId());
                Optional<Category> categoryOpt = categoryRepository.findByIdOptional(categoryId);
                if (categoryOpt.isEmpty()) {
                    throw new IllegalArgumentException("Category with ID '" + updateProductDTO.getCategoryId() + "' not found");
                }
            }

            productMapper.updateEntity(product, updateProductDTO);
            productRepository.persist(product);
            
            return Optional.of(productMapper.toDTO(product));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public boolean activate(String id) {
        try {
            Long longId = Long.parseLong(id);
            if (productRepository.findByIdOptional(longId).isPresent()) {
                productRepository.activate(longId);
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deactivate(String id) {
        try {
            Long longId = Long.parseLong(id);
            if (productRepository.findByIdOptional(longId).isPresent()) {
                productRepository.deactivate(longId);
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    @Transactional
    public boolean delete(String id) {
        return deactivate(id);
    }

    @Override
    @Transactional
    public Optional<ProductDTO> addStock(String id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        try {
            Long longId = Long.parseLong(id);
            Optional<Product> productOpt = productRepository.findByIdOptional(longId);
            
            if (productOpt.isEmpty()) {
                return Optional.empty();
            }

            Product product = productOpt.get();
            product.addStock(quantity);
            productRepository.persist(product);
            
            return Optional.of(productMapper.toDTO(product));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public Optional<ProductDTO> reduceStock(String id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        try {
            Long longId = Long.parseLong(id);
            Optional<Product> productOpt = productRepository.findByIdOptional(longId);
            
            if (productOpt.isEmpty()) {
                return Optional.empty();
            }

            Product product = productOpt.get();
            if (!product.reduceStock(quantity)) {
                throw new IllegalArgumentException("Insufficient stock. Available: " + product.getStockQuantity() + ", Requested: " + quantity);
            }
            
            productRepository.persist(product);
            return Optional.of(productMapper.toDTO(product));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsBySku(String sku) {
        return productRepository.findBySku(sku).isPresent();
    }

    @Override
    public boolean existsBySkuAndNotId(String sku, String excludeId) {
        try {
            Long longId = excludeId != null ? Long.parseLong(excludeId) : null;
            return productRepository.existsBySkuAndNotId(sku, longId);
        } catch (NumberFormatException e) {
            return productRepository.existsBySkuAndNotId(sku, null);
        }
    }

    @Override
    public long countActive() {
        return productRepository.countActive();
    }

    @Override
    public long countByCategory(String categoryId) {
        try {
            Long longCategoryId = Long.parseLong(categoryId);
            return productRepository.countByCategory(longCategoryId);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public long count() {
        return productRepository.count();
    }
}
