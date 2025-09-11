package org.acme.infrastructure.adapter.impl;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.application.dto.CreateProductDTO;
import org.acme.application.dto.ProductDTO;
import org.acme.application.mapper.CategoryMapper;
import org.acme.application.mapper.ProductMapper;
import org.acme.domain.document.CategoryDocument;
import org.acme.domain.document.ProductDocument;
import org.acme.infrastructure.adapter.ProductDataAdapter;
import org.acme.infrastructure.repository.CategoryDocumentRepository;
import org.acme.infrastructure.repository.ProductDocumentRepository;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de datos para Product usando MongoDB
 * Implementa la interfaz ProductDataAdapter para MongoDB
 */
@ApplicationScoped
@IfBuildProfile("mongodb")
public class ProductMongoDBAdapter implements ProductDataAdapter {

    @Inject
    ProductDocumentRepository productRepository;

    @Inject
    CategoryDocumentRepository categoryRepository;

    @Inject
    ProductMapper productMapper;

    @Inject
    CategoryMapper categoryMapper;

    @Override
    public ProductDTO create(CreateProductDTO createProductDTO) {
        if (createProductDTO.getSku() != null && 
            productRepository.findBySku(createProductDTO.getSku()).isPresent()) {
            throw new IllegalArgumentException("Product with SKU '" + createProductDTO.getSku() + "' already exists");
        }

        if (createProductDTO.getCategoryId() != null) {
            Optional<CategoryDocument> categoryOpt = categoryRepository.findByIdString(createProductDTO.getCategoryId());
            if (categoryOpt.isEmpty()) {
                throw new IllegalArgumentException("Category with ID '" + createProductDTO.getCategoryId() + "' not found");
            }
        }

        ProductDocument document = productMapper.toDocument(createProductDTO);
        productRepository.persist(document);
        
        return enrichProductWithCategory(productMapper.toDTO(document));
    }

    @Override
    public Optional<ProductDTO> findById(String id) {
        return productRepository.findByIdString(id)
                .map(productMapper::toDTO)
                .map(this::enrichProductWithCategory);
    }

    @Override
    public Optional<ProductDTO> findBySku(String sku) {
        return productRepository.findBySku(sku)
                .map(productMapper::toDTO)
                .map(this::enrichProductWithCategory);
    }

    @Override
    public List<ProductDTO> findAll(Page page) {
        List<ProductDocument> documents = productRepository.findAll(
                io.quarkus.panache.common.Sort.by("name")).page(page).list();
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findActive() {
        List<ProductDocument> documents = productRepository.findActive();
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findActive(Page page) {
        List<ProductDocument> documents = productRepository.findActive(page);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId) {
        List<ProductDocument> documents = productRepository.findByCategoryId(categoryId);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findByCategory(String categoryId, Page page) {
        try {
            ObjectId objectId = new ObjectId(categoryId);
            List<ProductDocument> documents = productRepository.findByCategory(objectId, page);
            return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment) {
        List<ProductDocument> documents = productRepository.findByNameContaining(nameFragment);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findByNameContaining(String nameFragment, Page page) {
        List<ProductDocument> documents = productRepository.findByNameContaining(nameFragment, page);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findInStock() {
        List<ProductDocument> documents = productRepository.findInStock();
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findOutOfStock() {
        List<ProductDocument> documents = productRepository.findOutOfStock();
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<ProductDocument> documents = productRepository.findByPriceRange(minPrice, maxPrice);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Page page) {
        List<ProductDocument> documents = productRepository.findByPriceRange(minPrice, maxPrice, page);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public List<ProductDTO> findWithFilters(String nameFilter, String categoryId, 
                                          BigDecimal minPrice, BigDecimal maxPrice, 
                                          Boolean inStock, Boolean activeFilter, Page page) {
        List<ProductDocument> documents = productRepository.findWithFilters(nameFilter, categoryId, 
                minPrice, maxPrice, inStock, activeFilter, page);
        return enrichProductsWithCategories(productMapper.documentsToDTOList(documents));
    }

    @Override
    public long countWithFilters(String nameFilter, String categoryId, 
                               BigDecimal minPrice, BigDecimal maxPrice, 
                               Boolean inStock, Boolean activeFilter) {
        return productRepository.countWithFilters(nameFilter, categoryId, 
                minPrice, maxPrice, inStock, activeFilter);
    }

    @Override
    public Optional<ProductDTO> update(String id, CreateProductDTO updateProductDTO) {
        Optional<ProductDocument> documentOpt = productRepository.findByIdString(id);
        
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        ProductDocument document = documentOpt.get();

        if (updateProductDTO.getSku() != null && 
            productRepository.existsBySkuAndNotId(updateProductDTO.getSku(), document.id)) {
            throw new IllegalArgumentException("Product with SKU '" + updateProductDTO.getSku() + "' already exists");
        }

        if (updateProductDTO.getCategoryId() != null) {
            Optional<CategoryDocument> categoryOpt = categoryRepository.findByIdString(updateProductDTO.getCategoryId());
            if (categoryOpt.isEmpty()) {
                throw new IllegalArgumentException("Category with ID '" + updateProductDTO.getCategoryId() + "' not found");
            }
        }

        productMapper.updateDocument(document, updateProductDTO);
        productRepository.update(document);
        
        return Optional.of(enrichProductWithCategory(productMapper.toDTO(document)));
    }

    @Override
    public boolean activate(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            if (productRepository.findByIdOptional(objectId).isPresent()) {
                productRepository.activate(objectId);
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public boolean deactivate(String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            if (productRepository.findByIdOptional(objectId).isPresent()) {
                productRepository.deactivate(objectId);
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public boolean delete(String id) {
        return deactivate(id);
    }

    @Override
    public Optional<ProductDTO> addStock(String id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Optional<ProductDocument> documentOpt = productRepository.findByIdString(id);
        
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        ProductDocument document = documentOpt.get();
        document.addStock(quantity);
        productRepository.update(document);
        
        return Optional.of(enrichProductWithCategory(productMapper.toDTO(document)));
    }

    @Override
    public Optional<ProductDTO> reduceStock(String id, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Optional<ProductDocument> documentOpt = productRepository.findByIdString(id);
        
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        ProductDocument document = documentOpt.get();
        if (!document.reduceStock(quantity)) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + document.stockQuantity + ", Requested: " + quantity);
        }
        
        productRepository.update(document);
        return Optional.of(enrichProductWithCategory(productMapper.toDTO(document)));
    }

    @Override
    public boolean existsBySku(String sku) {
        return productRepository.findBySku(sku).isPresent();
    }

    @Override
    public boolean existsBySkuAndNotId(String sku, String excludeId) {
        try {
            ObjectId objectId = excludeId != null ? new ObjectId(excludeId) : null;
            return productRepository.existsBySkuAndNotId(sku, objectId);
        } catch (IllegalArgumentException e) {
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
            ObjectId objectId = new ObjectId(categoryId);
            return productRepository.countByCategory(objectId);
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    @Override
    public long count() {
        return productRepository.count();
    }

    // Métodos auxiliares para enriquecer productos con información de categoría
    private ProductDTO enrichProductWithCategory(ProductDTO productDTO) {
        if (productDTO == null) {
            return null;
        }

        Optional<ProductDocument> documentOpt = productRepository.findByIdString(productDTO.getId());
        if (documentOpt.isPresent() && documentOpt.get().categoryId != null) {
            Optional<CategoryDocument> categoryOpt = categoryRepository.findByIdOptional(documentOpt.get().categoryId);
            if (categoryOpt.isPresent()) {
                productDTO.setCategory(categoryMapper.toDTO(categoryOpt.get()));
            }
        }

        return productDTO;
    }

    private List<ProductDTO> enrichProductsWithCategories(List<ProductDTO> products) {
        if (products == null || products.isEmpty()) {
            return products;
        }

        return products.stream()
                .map(this::enrichProductWithCategory)
                .toList();
    }
}
