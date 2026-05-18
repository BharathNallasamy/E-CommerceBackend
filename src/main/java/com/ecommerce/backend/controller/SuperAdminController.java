package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.DashboardStatsDto;
import com.ecommerce.backend.dto.UserCreateDto;
import com.ecommerce.backend.dto.UserUpdateDto;
import com.ecommerce.backend.entity.SystemSetting;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.service.SuperAdminService;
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
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Super-Admin Operations Controller", description = "Endpoints restricted to SUPER_ADMIN role for administrative oversight")
public class SuperAdminController {

    private final SuperAdminService superAdminService;

    // --- USER MANAGEMENT ---

    @GetMapping("/users")
    @Operation(summary = "Get list of all users and administrators", description = "Returns full profiles of all registered members across roles.")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(superAdminService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Get specific user profile by ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(superAdminService.getUserById(id));
    }

    @PostMapping("/users")
    @Operation(summary = "Create a new user or admin profile", description = "Explicitly creates accounts with specific roles (e.g. creating another ADMIN).")
    public ResponseEntity<User> createUser(@Valid @RequestBody UserCreateDto dto) {
        User createdUser = superAdminService.createUser(dto);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Update user details or active status", description = "Modifies profile settings, role assignments, or active flags.")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDto dto
    ) {
        User updatedUser = superAdminService.updateUser(id, dto);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/users/{id}/toggle-status")
    @Operation(summary = "Quick toggle active/inactive account status", description = "Deactivates users from accessing logins or reactivates them.")
    public ResponseEntity<User> toggleUserStatus(@PathVariable Long id) {
        User updatedUser = superAdminService.toggleUserStatus(id);
        return ResponseEntity.ok(updatedUser);
    }

    // --- SYSTEM CONFIGURATIONS ---

    @PostMapping("/settings")
    @Operation(summary = "Configure or update a system setting", description = "Saves configurations such as key='PAYMENT_GATEWAY' and value='STRIPE'.")
    public ResponseEntity<SystemSetting> configureSetting(
            @RequestParam String key,
            @RequestParam String value
    ) {
        SystemSetting setting = superAdminService.configureSetting(key.toUpperCase().trim(), value.trim());
        return ResponseEntity.ok(setting);
    }

    @GetMapping("/settings")
    @Operation(summary = "Get list of all active system settings")
    public ResponseEntity<List<SystemSetting>> getAllSettings() {
        return ResponseEntity.ok(superAdminService.getAllSettings());
    }

    // --- SALES & REVENUE REPORTS ---

    @GetMapping("/reports/dashboard")
    @Operation(summary = "Get comprehensive sales and revenue analytics", description = "Returns aggregated metrics on revenue, orders, and registered member counts.")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        DashboardStatsDto stats = superAdminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
}
