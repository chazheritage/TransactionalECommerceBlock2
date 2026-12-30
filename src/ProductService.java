package com.example.ecommerce.service;

import com.example.ecommerce.dto.product.*;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Vendor;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.VendorRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final VendorRepository vendorRepository;
    private final VendorOwnershipService vendorOwnershipService;

    public ProductService(
            ProductRepository productRepository,
            VendorRepository vendorRepository,
            VendorOwnershipService vendorOwnershipService) {

        this.productRepository = productRepository;
        this.vendorRepository = vendorRepository;
        this.vendorOwnershipService = vendorOwnershipService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found: " + id));

        return toResponse(product);
    }

    public ProductResponse createProduct(
            ProductRequest request,
            Authentication authentication) {

        if (productRepository.findBySku(request.sku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists.");
        }

        Vendor vendor = vendorOwnershipService.requireVendorAccess(
                authentication,
                request.vendorId()
        );

        Product product = new Product();
        product.setSku(request.sku());
        product.setProductName(request.productName());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setVendor(vendor);

        // The database trigger determines ProductStatus.
        // The initial value is only used before the insert.
        product.setProductStatus(
                request.quantity() == 0 ? "OUT_OF_STOCK" : "IN_STOCK"
        );

        return toResponse(productRepository.saveAndFlush(product));
    }

    public ProductResponse updateProduct(
            Integer id,
            ProductRequest request,
            Authentication authentication) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found: " + id));

        // First verify that the user owns the existing product.
        vendorOwnershipService.requireProductAccess(
                authentication,
                product
        );

        // Then verify that the requested vendor assignment is permitted.
        Vendor vendor = vendorOwnershipService.requireVendorAccess(
                authentication,
                request.vendorId()
        );

        productRepository.findBySku(request.sku())
                .filter(existing -> !existing.getProductId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("SKU already exists.");
                });

        product.setSku(request.sku());
        product.setProductName(request.productName());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setVendor(vendor);

        return toResponse(productRepository.saveAndFlush(product));
    }

    public void deleteProduct(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }

        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getProductId(),
                product.getSku(),
                product.getProductName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getProductStatus(),
                product.getVendor().getVendorId()
        );
    }
}