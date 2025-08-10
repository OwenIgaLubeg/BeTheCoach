package com.owen.bethecoach.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

@Data
public class PaymentAnalyticsDTO {
    private RevenueMetrics revenue;
    private UserMetrics userMetrics;
    private List<PackageMetrics> packageMetrics;
    private Map<String, Long> paymentMethodDistribution;
    private Map<String, List<Integer>> purchaseTimeDistribution;
    private List<TrendData> revenueTrend;

    @Data
    public static class RevenueMetrics {
        private BigDecimal totalRevenue;
        private BigDecimal monthlyRevenue;
        private BigDecimal weeklyRevenue;
        private BigDecimal averageOrderValue;
        private Double monthOverMonthGrowth;
        private Integer totalTransactions;
        private Double conversionRate;
    }

    @Data
    public static class UserMetrics {
        private Long totalPayingUsers;
        private Long newPayingUsers;
        private Double repeatPurchaseRate;
        private Double averageVotesPerUser;
        private Map<String, Long> userSegmentation;
        private Double retentionRate;
    }

    @Data
    public static class PackageMetrics {
        private String packageName;
        private Integer totalSales;
        private BigDecimal revenue;
        private Double percentageOfTotal;
        private Integer votesAwarded;
        private Double conversionRate;
    }

    @Data
    public static class TrendData {
        private String date;
        private BigDecimal revenue;
        private Integer transactions;
        private Integer newUsers;
        private Double averageOrderValue;
    }
}
