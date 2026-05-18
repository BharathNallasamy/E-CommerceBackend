package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.CategoryCreateDto;
import com.ecommerce.backend.dto.ProductCreateDto;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Operations Controller", description = "Endpoints restricted to ADMIN role for product catalog, orders, and review moderation")
public class AdminController {

    private final AdminService adminService;

    // --- CATEGORIES MANAGEMENT ---

    @PostMapping("/categories")
    @Operation(summary = "Create a new product category")
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryCreateDto dto) {
        Category category = adminService.createCategory(dto);
        return new ResponseEntity<>(category, HttpStatus.CREATED);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get list of all product categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(adminService.getAllCategories());
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update an existing category")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryCreateDto dto
    ) {
        Category category = adminService.updateCategory(id, dto);
        return ResponseEntity.ok(category);
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Delete an empty category")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // --- PRODUCTS MANAGEMENT ---

    @PostMapping("/products")
    @Operation(summary = "Create a new catalog product")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductCreateDto dto) {
        Product product = adminService.createProduct(dto);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update an existing catalog product details")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductCreateDto dto
    ) {
        Product product = adminService.updateProduct(id, dto);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Deactivate/Soft-delete product", description = "Deactivates the product so it is hidden from the user's catalog.")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/products")
    @Operation(summary = "Get all catalog products (active and inactive)", description = "Returns full list for administrative reference.")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(adminService.getAllProducts());
    }

    // --- ORDERS MANAGEMENT ---

    @GetMapping("/orders")
    @Operation(summary = "Get all customer orders", description = "Returns complete order history sorted by most recent first.")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Get specific order details")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getOrderById(id));
    }

    @PatchMapping("/orders/{id}/status")
    @Operation(summary = "Update order or shipping status", description = "Sets status like SHIPPED, DELIVERED, or CANCELLED.")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status
    ) {
        Order order = adminService.updateOrderStatus(id, status);
        return ResponseEntity.ok(order);
    }

    // --- REVIEWS MODERATION ---

    @GetMapping("/reviews/pending")
    @Operation(summary = "Get all reviews awaiting moderation", description = "List new product feedback requiring approval.")
    public ResponseEntity<List<Review>> getPendingReviews() {
        return ResponseEntity.ok(adminService.getPendingReviews());
    }

    @GetMapping("/reviews")
    @Operation(summary = "Get all reviews (approved, pending, rejected)")
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(adminService.getAllReviews());
    }

    @PatchMapping("/reviews/{id}/approve")
    @Operation(summary = "Approve review", description = "Approves a review to make it visible to clients browsing the product page.")
    public ResponseEntity<Review> approveReview(@PathVariable Long id) {
        Review approvedReview = adminService.approveReview(id);
        return ResponseEntity.ok(approvedReview);
    }

    @PatchMapping("/reviews/{id}/reject")
    @Operation(summary = "Reject review", description = "Marks a review as REJECTED so it remains hidden.")
    public ResponseEntity<Review> rejectReview(@PathVariable Long id) {
        Review rejectedReview = adminService.rejectReview(id);
        return ResponseEntity.ok(rejectedReview);
    }

    @DeleteMapping("/reviews/{id}")
    @Operation(summary = "Hard delete review", description = "Deletes review feedback from the database permanently.")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        adminService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
