package com.example.ecommerce.controller;

import com.example.ecommerce.dto.product.ProductRequest;
import com.example.ecommerce.dto.product.ProductResponse;
import com.example.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Customers, vendors, and administrators can view products.
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'VENDOR', 'ADMIN')")
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    // Customers, vendors, and administrators can view one product.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'VENDOR', 'ADMIN')")
    public ProductResponse getProduct(@PathVariable Integer id) {
        return productService.getProduct(id);
    }

    // Only vendors and administrators can create products.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest request,
            Authentication authentication) {

        return productService.createProduct(request, authentication);
    }

    // Only vendors and administrators can update products.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ProductResponse updateProduct(
            @PathVariable Integer id,
            @Valid @RequestBody ProductRequest request,
            Authentication authentication) {

        return productService.updateProduct(
                id,
                request,
                authentication
        );
    }

    // Only administrators can delete products.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
    }
}