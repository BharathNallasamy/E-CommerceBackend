package com.ecommerce.backend.seeder;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final ReviewRepository reviewRepository;
    private final SystemSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Starting database seeding process...");

        // 1. Seed Roles/Users if they do not exist
        if (userRepository.count() == 0) {
            log.info("Seeding user accounts...");

            // Super-Admin
            User superAdmin = User.builder()
                    .username("superadmin")
                    .password(passwordEncoder.encode("superadmin123"))
                    .email("superadmin@ecommerce.com")
                    .fullName("Super Admin Principal")
                    .role(Role.SUPER_ADMIN)
                    .active(true)
                    .build();
            userRepository.save(superAdmin);

            // Admin
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@ecommerce.com")
                    .fullName("Product Moderator Admin")
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);

            // Standard User
            User user = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@ecommerce.com")
                    .fullName("John Doe Customer")
                    .role(Role.USER)
                    .active(true)
                    .build();

            // Add Address to standard user
            Address address = Address.builder()
                    .street("123 Main St")
                    .city("New York")
                    .state("NY")
                    .zipCode("10001")
                    .country("USA")
                    .build();
            user.addAddress(address);

            // Add Payment Method to standard user
            PaymentMethod payment = PaymentMethod.builder()
                    .provider("CREDIT_CARD")
                    .accountIdentifier("VISA *1111")
                    .build();
            user.addPaymentMethod(payment);

            userRepository.save(user);
            log.info("Accounts seeded successfully: superadmin/superadmin123, admin/admin123, user/user123");
        }

        // 2. Seed Categories
        Category electronics = null;
        Category books = null;
        Category fashion = null;
        if (categoryRepository.count() == 0) {
            log.info("Seeding product categories...");
            electronics = Category.builder().name("Electronics").description("High tech smart gadgets and accessories").build();
            books = Category.builder().name("Books").description("Educational textbooks, literature, and manuals").build();
            fashion = Category.builder().name("Fashion").description("Premium garments, shoes, and clothing accessories").build();
            
            categoryRepository.saveAll(List.of(electronics, books, fashion));
        } else {
            electronics = categoryRepository.findByName("Electronics").orElse(null);
            books = categoryRepository.findByName("Books").orElse(null);
            fashion = categoryRepository.findByName("Fashion").orElse(null);
        }

        // 3. Seed Products
        Product phone = null;
        Product laptop = null;
        if (productRepository.count() == 0 && electronics != null && books != null && fashion != null) {
            log.info("Seeding products...");
            phone = Product.builder()
                    .name("Smart Phone 15 Pro")
                    .description("Latest model smartphone with a dynamic camera island, 256GB storage, and titanium frame.")
                    .price(new BigDecimal("999.99"))
                    .stockQuantity(45)
                    .category(electronics)
                    .imageUrl("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?q=80&w=400&auto=format&fit=crop")
                    .active(true)
                    .build();

            laptop = Product.builder()
                    .name("UltraBook Pro 16")
                    .description("Professional programming laptop, 32GB RAM, 1TB SSD, and liquid retina screen.")
                    .price(new BigDecimal("1499.99"))
                    .stockQuantity(15)
                    .category(electronics)
                    .imageUrl("https://images.unsplash.com/photo-1496181130204-755241544e35?q=80&w=400&auto=format&fit=crop")
                    .active(true)
                    .build();

            Product book1 = Product.builder()
                    .name("Spring Boot Mastery Guide")
                    .description("The ultimate guide to building enterprise-ready, role-based microservices using Java 21 and Spring Boot.")
                    .price(new BigDecimal("45.50"))
                    .stockQuantity(120)
                    .category(books)
                    .imageUrl("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=400&auto=format&fit=crop")
                    .active(true)
                    .build();

            Product jacket = Product.builder()
                    .name("Classic Black Leather Jacket")
                    .description("Windproof, genuine leather vintage jacket. Perfect for all seasons.")
                    .price(new BigDecimal("189.95"))
                    .stockQuantity(28)
                    .category(fashion)
                    .imageUrl("https://images.unsplash.com/photo-1551028719-00167b16eac5?q=80&w=400&auto=format&fit=crop")
                    .active(true)
                    .build();

            productRepository.saveAll(List.of(phone, laptop, book1, jacket));
            log.info("Products seeded successfully.");
        } else {
            List<Product> products = productRepository.findAll();
            if (!products.isEmpty()) {
                phone = products.stream().filter(p -> p.getName().contains("Phone")).findFirst().orElse(null);
                laptop = products.stream().filter(p -> p.getName().contains("UltraBook")).findFirst().orElse(null);
            }
        }

        // 4. Seed Coupons
        if (couponRepository.count() == 0) {
            log.info("Seeding coupons...");
            Coupon coupon10 = Coupon.builder()
                    .code("SAVE10")
                    .discountPercentage(new BigDecimal("10.00"))
                    .active(true)
                    .expirationDate(LocalDate.now().plusYears(1))
                    .build();

            Coupon coupon20 = Coupon.builder()
                    .code("WELCOME20")
                    .discountPercentage(new BigDecimal("20.00"))
                    .active(true)
                    .expirationDate(LocalDate.now().plusYears(1))
                    .build();

            Coupon expiredCoupon = Coupon.builder()
                    .code("EXPIRED")
                    .discountPercentage(new BigDecimal("50.00"))
                    .active(true)
                    .expirationDate(LocalDate.now().minusDays(5)) // Already expired
                    .build();

            couponRepository.saveAll(List.of(coupon10, coupon20, expiredCoupon));
            log.info("Coupons seeded successfully.");
        }

        // 5. Seed Reviews (one approved and one pending)
        if (reviewRepository.count() == 0 && phone != null && laptop != null) {
            log.info("Seeding product reviews...");
            User customer = userRepository.findByUsername("user").orElse(null);
            if (customer != null) {
                // Approved Review
                Review review1 = Review.builder()
                        .user(customer)
                        .product(phone)
                        .rating(5)
                        .comment("Phenomenal smartphone! The battery lasts for days and the camera is extremely crisp.")
                        .status(ReviewStatus.APPROVED)
                        .build();

                // Pending Review (for Admin moderation testing)
                Review review2 = Review.builder()
                        .user(customer)
                        .product(laptop)
                        .rating(4)
                        .comment("Super high-performance machine. It compiled my Spring application in seconds! Only downside is the fan noise.")
                        .status(ReviewStatus.PENDING)
                        .build();

                reviewRepository.saveAll(List.of(review1, review2));
                log.info("Reviews seeded successfully.");
            }
        }

        // 6. Seed System Settings
        if (settingRepository.count() == 0) {
            log.info("Seeding system configuration settings...");
            SystemSetting gateway = SystemSetting.builder()
                    .key("PAYMENT_GATEWAY")
                    .value("STRIPE")
                    .build();

            SystemSetting shippingRule = SystemSetting.builder()
                    .key("SHIPPING_RULE")
                    .value("BASE_RATE_5_USD_FREE_OVER_50_USD")
                    .build();

            settingRepository.saveAll(List.of(gateway, shippingRule));
            log.info("System settings seeded successfully.");
        }

        log.info("Database seeding process completed successfully!");
    }
}
