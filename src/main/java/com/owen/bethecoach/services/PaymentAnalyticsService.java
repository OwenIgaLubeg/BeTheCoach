package com.owen.bethecoach.services;

import com.owen.bethecoach.dto.PaymentAnalyticsDTO;
import com.owen.bethecoach.dto.PaymentAnalyticsDTO.*;
import com.owen.bethecoach.models.PaymentTransaction;
import com.owen.bethecoach.models.VotePackage;
import com.owen.bethecoach.repositories.PaymentTransactionRepository;
import com.owen.bethecoach.repositories.VotePackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentAnalyticsService {

    @Autowired
    private PaymentTransactionRepository transactionRepository;

    @Autowired
    private VotePackageRepository votePackageRepository;

    public PaymentAnalyticsDTO getAnalytics() {
        PaymentAnalyticsDTO analytics = new PaymentAnalyticsDTO();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0);
        LocalDateTime weekStart = now.with(DayOfWeek.MONDAY).withHour(0).withMinute(0);
        
        // Get completed transactions
        List<PaymentTransaction> completedTransactions = transactionRepository
            .findCompletedTransactionsInDateRange(monthStart.minusMonths(1), now);
            
        // Calculate revenue metrics
        analytics.setRevenue(calculateRevenueMetrics(completedTransactions, monthStart, weekStart));
        
        // Calculate user metrics
        analytics.setUserMetrics(calculateUserMetrics(completedTransactions, monthStart));
        
        // Calculate package metrics
        analytics.setPackageMetrics(calculatePackageMetrics(completedTransactions));
        
        // Calculate payment method distribution
        analytics.setPaymentMethodDistribution(calculatePaymentMethodDistribution(completedTransactions));
        
        // Calculate purchase time distribution
        analytics.setPurchaseTimeDistribution(calculatePurchaseTimeDistribution(completedTransactions));
        
        // Calculate revenue trends
        analytics.setRevenueTrend(calculateRevenueTrend(completedTransactions));
        
        return analytics;
    }

    private RevenueMetrics calculateRevenueMetrics(
            List<PaymentTransaction> transactions,
            LocalDateTime monthStart,
            LocalDateTime weekStart) {
        
        RevenueMetrics metrics = new RevenueMetrics();
        
        // Total revenue
        BigDecimal totalRevenue = transactions.stream()
            .map(PaymentTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setTotalRevenue(totalRevenue);
        
        // Monthly revenue
        BigDecimal monthlyRevenue = transactions.stream()
            .filter(t -> t.getCreatedAt().isAfter(monthStart))
            .map(PaymentTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setMonthlyRevenue(monthlyRevenue);
        
        // Weekly revenue
        BigDecimal weeklyRevenue = transactions.stream()
            .filter(t -> t.getCreatedAt().isAfter(weekStart))
            .map(PaymentTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setWeeklyRevenue(weeklyRevenue);
        
        // Average order value
        metrics.setAverageOrderValue(totalRevenue.divide(
            BigDecimal.valueOf(transactions.size()), 2, RoundingMode.HALF_UP));
        
        // Month over month growth
        BigDecimal lastMonthRevenue = transactions.stream()
            .filter(t -> t.getCreatedAt().isBefore(monthStart) && 
                        t.getCreatedAt().isAfter(monthStart.minusMonths(1)))
            .map(PaymentTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        if (lastMonthRevenue.compareTo(BigDecimal.ZERO) > 0) {
            double growth = monthlyRevenue.subtract(lastMonthRevenue)
                .divide(lastMonthRevenue, 4, RoundingMode.HALF_UP)
                .doubleValue() * 100;
            metrics.setMonthOverMonthGrowth(growth);
        }
        
        metrics.setTotalTransactions(transactions.size());
        
        return metrics;
    }

    private UserMetrics calculateUserMetrics(
            List<PaymentTransaction> transactions,
            LocalDateTime monthStart) {
        
        UserMetrics metrics = new UserMetrics();
        
        // Total paying users
        Set<Long> allUsers = transactions.stream()
            .map(t -> t.getUser().getId())
            .collect(Collectors.toSet());
        metrics.setTotalPayingUsers((long) allUsers.size());
        
        // New paying users this month
        Set<Long> newUsers = transactions.stream()
            .filter(t -> t.getCreatedAt().isAfter(monthStart))
            .map(t -> t.getUser().getId())
            .collect(Collectors.toSet());
        metrics.setNewPayingUsers((long) newUsers.size());
        
        // Repeat purchase rate
        Map<Long, Long> purchasesPerUser = transactions.stream()
            .collect(Collectors.groupingBy(
                t -> t.getUser().getId(),
                Collectors.counting()
            ));
        
        long repeatUsers = purchasesPerUser.values().stream()
            .filter(count -> count > 1)
            .count();
            
        metrics.setRepeatPurchaseRate(
            repeatUsers / (double) purchasesPerUser.size() * 100);
        
        // Average votes per user
        Map<Long, Integer> votesPerUser = transactions.stream()
            .collect(Collectors.groupingBy(
                t -> t.getUser().getId(),
                Collectors.summingInt(t -> t.getVotePackage().getTotalVotes())
            ));
            
        double avgVotes = votesPerUser.values().stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0);
        metrics.setAverageVotesPerUser(avgVotes);
        
        return metrics;
    }

    private List<PackageMetrics> calculatePackageMetrics(List<PaymentTransaction> transactions) {
        Map<Long, PackageMetrics> metricsMap = new HashMap<>();
        
        transactions.forEach(transaction -> {
            VotePackage pkg = transaction.getVotePackage();
            PackageMetrics metrics = metricsMap.computeIfAbsent(
                pkg.getId(),
                k -> {
                    PackageMetrics m = new PackageMetrics();
                    m.setPackageName(pkg.getName());
                    m.setTotalSales(0);
                    m.setRevenue(BigDecimal.ZERO);
                    m.setVotesAwarded(0);
                    return m;
                }
            );
            
            metrics.setTotalSales(metrics.getTotalSales() + 1);
            metrics.setRevenue(metrics.getRevenue().add(transaction.getAmount()));
            metrics.setVotesAwarded(metrics.getVotesAwarded() + pkg.getTotalVotes());
        });
        
        BigDecimal totalRevenue = transactions.stream()
            .map(PaymentTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        return metricsMap.values().stream()
            .peek(m -> m.setPercentageOfTotal(
                m.getRevenue().divide(totalRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue()
            ))
            .sorted(Comparator.comparing(PackageMetrics::getRevenue).reversed())
            .collect(Collectors.toList());
    }

    private Map<String, Long> calculatePaymentMethodDistribution(List<PaymentTransaction> transactions) {
        return transactions.stream()
            .collect(Collectors.groupingBy(
                t -> t.getPaymentMethod().toString(),
                Collectors.counting()
            ));
    }

    private Map<String, List<Integer>> calculatePurchaseTimeDistribution(
            List<PaymentTransaction> transactions) {
        
        Map<String, List<Integer>> distribution = new HashMap<>();
        
        // Initialize hours array for each day of week
        Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
            .forEach(day -> distribution.put(day, new ArrayList<>(Collections.nCopies(24, 0))));
        
        // Count transactions by hour for each day
        transactions.forEach(transaction -> {
            String dayOfWeek = transaction.getCreatedAt().getDayOfWeek().toString();
            int hour = transaction.getCreatedAt().getHour();
            List<Integer> hours = distribution.get(dayOfWeek);
            hours.set(hour, hours.get(hour) + 1);
        });
        
        return distribution;
    }

    private List<TrendData> calculateRevenueTrend(List<PaymentTransaction> transactions) {
        Map<LocalDate, List<PaymentTransaction>> transactionsByDate = transactions.stream()
            .collect(Collectors.groupingBy(
                t -> t.getCreatedAt().toLocalDate()
            ));
            
        return transactionsByDate.entrySet().stream()
            .map(entry -> {
                TrendData trend = new TrendData();
                trend.setDate(entry.getKey().toString());
                
                List<PaymentTransaction> dailyTransactions = entry.getValue();
                
                trend.setRevenue(dailyTransactions.stream()
                    .map(PaymentTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                    
                trend.setTransactions(dailyTransactions.size());
                
                trend.setNewUsers((int) dailyTransactions.stream()
                    .map(t -> t.getUser().getId())
                    .distinct()
                    .count());
                    
                trend.setAverageOrderValue(trend.getRevenue()
                    .divide(BigDecimal.valueOf(trend.getTransactions()), 2, RoundingMode.HALF_UP)
                    .doubleValue());
                    
                return trend;
            })
            .sorted(Comparator.comparing(TrendData::getDate))
            .collect(Collectors.toList());
    }
}
