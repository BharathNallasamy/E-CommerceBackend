package com.ecommerce.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private BigDecimal discountPercentage; // e.g. 15.00 for 15% discount

    @Builder.Default
    private boolean active = true;

    @Column(nullable = false)
    private LocalDate expirationDate;

    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }
}
