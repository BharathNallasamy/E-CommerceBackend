package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDto {
    private long totalOrders;
    private BigDecimal totalRevenue;
    private long pendingOrders;
    private long totalUsers;
    private long totalAdmins;
    private long totalProducts;
}
