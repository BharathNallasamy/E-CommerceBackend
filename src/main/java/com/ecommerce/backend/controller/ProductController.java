package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.Review;
import com.ecommerce.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Catalog Controller", description = "Public endpoints for catalog browsing, search, and review reading")
public class ProductController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Browse products with search & category filters", description = "Returns active catalog items. Both category and keyword filters are optional.")
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword
    ) {
        List<Product> products = userService.browseProducts(categoryId, keyword);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve specific product details", description = "Returns catalog attributes of a specific active product.")
    public ResponseEntity<Product> getProductDetails(@PathVariable Long id) {
        Product product = userService.getProductDetails(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Retrieve approved product reviews", description = "Returns list of approved customer feedback (stars & descriptions) for a product.")
    public ResponseEntity<List<Review>> getApprovedReviews(@PathVariable("id") Long productId) {
        List<Review> reviews = userService.getApprovedReviews(productId);
        return ResponseEntity.ok(reviews);
    }
}
