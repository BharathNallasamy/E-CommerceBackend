package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Customer Operations Controller", description = "Endpoints restricted to authenticated customers for checkout, profile management, order tracking, and product reviews")
public class UserController {

    private final UserService userService;

    // --- PROFILE MANAGEMENT ---

    @GetMapping("/profile")
    @Operation(summary = "Get current logged-in user profile", description = "Returns full profile including lists of saved addresses and payment cards.")
    public ResponseEntity<User> getMyProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile personal information", description = "Updates full name or email address. Validates email format.")
    public ResponseEntity<User> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestParam String fullName,
            @RequestParam String email
    ) {
        User updated = userService.updateProfile(user, fullName, email);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/addresses")
    @Operation(summary = "Get all saved shipping addresses")
    public ResponseEntity<List<Address>> getMyAddresses(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.getAddresses(user));
    }

    @PostMapping("/addresses")
    @Operation(summary = "Add a new shipping address to profile")
    public ResponseEntity<Address> addAddress(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddressDto dto
    ) {
        Address address = userService.addAddress(user, dto);
        return new ResponseEntity<>(address, HttpStatus.CREATED);
    }

    @DeleteMapping("/addresses/{id}")
    @Operation(summary = "Delete a saved address from profile")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        userService.deleteAddress(user, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/payment-methods")
    @Operation(summary = "Get all saved payment cards or wallets")
    public ResponseEntity<List<PaymentMethod>> getMyPaymentMethods(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.getPaymentMethods(user));
    }

    @PostMapping("/payment-methods")
    @Operation(summary = "Add a new saved payment card or wallet to profile")
    public ResponseEntity<PaymentMethod> addPaymentMethod(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentMethodDto dto
    ) {
        PaymentMethod payment = userService.addPaymentMethod(user, dto);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @DeleteMapping("/payment-methods/{id}")
    @Operation(summary = "Delete a saved payment card or wallet from profile")
    public ResponseEntity<Void> deletePaymentMethod(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        userService.deletePaymentMethod(user, id);
        return ResponseEntity.noContent().build();
    }

    // --- CART & TRANSACTION CHECKOUT ---

    @GetMapping("/coupons/validate")
    @Operation(summary = "Validate a promo coupon code", description = "Verifies active status and expiration date. Returns details or error.")
    public ResponseEntity<Coupon> validateCoupon(@RequestParam String code) {
        Coupon coupon = userService.validateCoupon(code);
        return ResponseEntity.ok(coupon);
    }

    @PostMapping("/checkout")
    @Operation(summary = "Checkout shopping cart and place order", description = "Verifies inventory, deducts product stock, applies discounts, snapshots address/payment cards, and generates an order.")
    public ResponseEntity<Order> checkout(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CheckoutDto dto
    ) {
        Order order = userService.checkout(user, dto);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    // --- ORDER TRACKING ---

    @GetMapping("/orders")
    @Operation(summary = "Get purchase order history", description = "Returns customer's past orders sorted by date descending.")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal User user) {
        List<Order> orders = userService.getMyOrders(user);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Get specific order details and tracking status")
    public ResponseEntity<Order> getMyOrderDetails(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        Order order = userService.getMyOrderDetails(user, id);
        return ResponseEntity.ok(order);
    }

    // --- LEAVE PRODUCT REVIEWS ---

    @PostMapping("/reviews")
    @Operation(summary = "Submit a rating & review on a product", description = "Creates a review that starts as PENDING for admin moderation.")
    public ResponseEntity<Review> leaveReview(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ReviewCreateDto dto
    ) {
        Review review = userService.leaveReview(user, dto);
        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }
}
