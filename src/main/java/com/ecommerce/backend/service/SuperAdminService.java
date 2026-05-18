package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.DashboardStatsDto;
import com.ecommerce.backend.dto.UserCreateDto;
import com.ecommerce.backend.dto.UserUpdateDto;
import com.ecommerce.backend.entity.Role;
import com.ecommerce.backend.entity.SystemSetting;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.SystemSettingRepository;
import com.ecommerce.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuperAdminService {

    private final UserRepository userRepository;
    private final SystemSettingRepository settingRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    // --- USER MANAGEMENT ---

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Transactional
    public User createUser(UserCreateDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .fullName(dto.getFullName())
                .role(dto.getRole())
                .active(true)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, UserUpdateDto dto) {
        User user = getUserById(id);
        
        // Ensure email is not duplicated if modified
        if (!user.getEmail().equalsIgnoreCase(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email is already in use by another account");
        }

        user.setEmail(dto.getEmail());
        user.setFullName(dto.getFullName());
        user.setRole(dto.getRole());
        user.setActive(dto.getActive());

        return userRepository.save(user);
    }

    @Transactional
    public User toggleUserStatus(Long id) {
        User user = getUserById(id);
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    // --- SYSTEM CONFIGURATIONS ---

    @Transactional
    public SystemSetting configureSetting(String key, String value) {
        SystemSetting setting = settingRepository.findByKey(key)
                .orElse(SystemSetting.builder().key(key).build());
        setting.setValue(value);
        return settingRepository.save(setting);
    }

    public List<SystemSetting> getAllSettings() {
        return settingRepository.findAll();
    }

    // --- REPORTS & SALES ANALYTICS ---

    public DashboardStatsDto getDashboardStats() {
        return DashboardStatsDto.builder()
                .totalOrders(orderRepository.countTotalOrders())
                .totalRevenue(orderRepository.calculateTotalRevenue())
                .pendingOrders(orderRepository.countPendingOrders())
                .totalUsers(userRepository.countByRole(Role.USER))
                .totalAdmins(userRepository.countByRole(Role.ADMIN))
                .totalProducts(productRepository.count())
                .build();
    }
}
