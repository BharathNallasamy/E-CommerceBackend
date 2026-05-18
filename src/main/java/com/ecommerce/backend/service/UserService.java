package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    // --- PRODUCT BROWSING ---

    public List<Product> browseProducts(Long categoryId, String keyword) {
        if (categoryId != null && keyword != null && !keyword.trim().isEmpty()) {
            return productRepository.searchActiveProductsByCategory(categoryId, keyword.trim());
        } else if (categoryId != null) {
            return productRepository.findByActiveTrueAndCategoryId(categoryId);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            return productRepository.searchActiveProducts(keyword.trim());
        } else {
            return productRepository.findByActiveTrue();
        }
    }

    public Product getProductDetails(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        if (!product.isActive()) {
            throw new BadRequestException("This product is no longer available.");
        }
        return product;
    }

    public List<Review> getApprovedReviews(Long productId) {
        Product product = getProductDetails(productId);
        return reviewRepository.findByProductAndStatus(product, ReviewStatus.APPROVED);
    }

    // --- PROFILE & ADDRESS & PAYMENT METHODS MANAGEMENT ---

    @Transactional
    public User updateProfile(User user, String fullName, String email) {
        // Ensure email isn't taken
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email is already in use by another account.");
        }
        user.setFullName(fullName);
        user.setEmail(email);
        return userRepository.save(user);
    }

    public List<Address> getAddresses(User user) {
        return user.getAddresses();
    }

    @Transactional
    public Address addAddress(User user, AddressDto dto) {
        Address address = Address.builder()
                .street(dto.getStreet())
                .city(dto.getCity())
                .state(dto.getState())
                .zipCode(dto.getZipCode())
                .country(dto.getCountry())
                .user(user)
                .build();
        user.addAddress(address);
        userRepository.save(user);
        // Find and return the saved address
        return user.getAddresses().get(user.getAddresses().size() - 1);
    }

    @Transactional
    public void deleteAddress(User user, Long addressId) {
        Address addressToDelete = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Address not found on your profile with ID: " + addressId));
        user.removeAddress(addressToDelete);
        userRepository.save(user);
    }

    public List<PaymentMethod> getPaymentMethods(User user) {
        return user.getPaymentMethods();
    }

    @Transactional
    public PaymentMethod addPaymentMethod(User user, PaymentMethodDto dto) {
        PaymentMethod paymentMethod = PaymentMethod.builder()
                .provider(dto.getProvider())
                .accountIdentifier(dto.getAccountIdentifier())
                .user(user)
                .build();
        user.addPaymentMethod(paymentMethod);
        userRepository.save(user);
        return user.getPaymentMethods().get(user.getPaymentMethods().size() - 1);
    }

    @Transactional
    public void deletePaymentMethod(User user, Long paymentMethodId) {
        PaymentMethod paymentMethodToDelete = user.getPaymentMethods().stream()
                .filter(p -> p.getId().equals(paymentMethodId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Payment method not found on your profile with ID: " + paymentMethodId));
        user.removePaymentMethod(paymentMethodToDelete);
        userRepository.save(user);
    }

    // --- CART & CHECKOUT ---

    public Coupon validateCoupon(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        Coupon coupon = couponRepository.findByCodeAndActiveTrue(code.toUpperCase().trim())
                .orElseThrow(() -> new BadRequestException("Coupon code is invalid or inactive."));
        
        if (coupon.isExpired()) {
            throw new BadRequestException("Coupon code has expired.");
        }
        return coupon;
    }

    @Transactional
    public Order checkout(User user, CheckoutDto dto) {
        // 1. Fetch shipping address
        Address address = user.getAddresses().stream()
                .filter(a -> a.getId().equals(dto.getShippingAddressId()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Invalid shipping address selected from your profile."));

        String shippingAddressStr = String.format("%s, %s, %s, %s, %s", 
                address.getStreet(), address.getCity(), address.getState(), address.getZipCode(), address.getCountry());

        // 2. Fetch payment method
        PaymentMethod payment = user.getPaymentMethods().stream()
                .filter(p -> p.getId().equals(dto.getPaymentMethodId()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Invalid payment method selected from your profile."));

        String paymentMethodStr = String.format("%s (%s)", payment.getProvider(), payment.getAccountIdentifier());

        // 3. Process cart items, calculate cost and validate stock inventory
        BigDecimal subTotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItemDto itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemDto.getProductId()));

            if (!product.isActive()) {
                throw new BadRequestException("Product '" + product.getName() + "' is no longer available.");
            }

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new BadRequestException("Insufficient inventory for '" + product.getName() + "'. Remaining stock: " + product.getStockQuantity());
            }

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemDto.getQuantity());
            productRepository.save(product);

            // Calculate item price
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            subTotal = subTotal.add(itemTotal);

            // Build OrderItem
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemDto.getQuantity())
                    .priceAtPurchase(product.getPrice())
                    .build();
            
            orderItems.add(orderItem);
        }

        // 4. Handle coupon discount if present
        BigDecimal discount = BigDecimal.ZERO;
        String couponCodeStr = null;
        if (dto.getCouponCode() != null && !dto.getCouponCode().trim().isEmpty()) {
            Coupon coupon = validateCoupon(dto.getCouponCode());
            if (coupon != null) {
                couponCodeStr = coupon.getCode();
                BigDecimal discountPercentage = coupon.getDiscountPercentage();
                discount = subTotal.multiply(discountPercentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
        }

        BigDecimal totalAmount = subTotal.subtract(discount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        // 5. Construct and Save Order
        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .shippingAddress(shippingAddressStr)
                .paymentMethod(paymentMethodStr)
                .couponApplied(couponCodeStr)
                .build();

        for (OrderItem item : orderItems) {
            order.addOrderItem(item);
        }

        return orderRepository.save(order);
    }

    // --- ORDER TRACKING ---

    public List<Order> getMyOrders(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public Order getMyOrderDetails(User user, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        // Verify this order belongs to the user or they are an admin
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() == Role.USER) {
            throw new BadRequestException("You do not have permission to view this order.");
        }
        return order;
    }

    // --- LEAVE PRODUCT REVIEWS ---

    @Transactional
    public Review leaveReview(User user, ReviewCreateDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + dto.getProductId()));
        
        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(dto.getRating())
                .comment(dto.getComment())
                .status(ReviewStatus.PENDING) // Always PENDING for Admin Moderation
                .build();

        return reviewRepository.save(review);
    }
}
