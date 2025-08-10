package com.owen.bethecoach.services;

import com.owen.bethecoach.dto.PaymentAnalyticsDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class AnalyticsExportService {

    @Autowired
    private PaymentAnalyticsService analyticsService;

    public byte[] exportToExcel() {
        PaymentAnalyticsDTO analytics = analyticsService.getAnalytics();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            // Revenue Sheet
            Sheet revenueSheet = workbook.createSheet("Revenue Metrics");
            createRevenueSheet(revenueSheet, analytics);

            // User Metrics Sheet
            Sheet userSheet = workbook.createSheet("User Metrics");
            createUserMetricsSheet(userSheet, analytics);

            // Package Performance Sheet
            Sheet packageSheet = workbook.createSheet("Package Performance");
            createPackageSheet(packageSheet, analytics);

            // Payment Methods Sheet
            Sheet paymentSheet = workbook.createSheet("Payment Methods");
            createPaymentMethodSheet(paymentSheet, analytics);

            // Revenue Trend Sheet
            Sheet trendSheet = workbook.createSheet("Revenue Trend");
            createTrendSheet(trendSheet, analytics);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export analytics to Excel", e);
        }
    }

    public byte[] exportToCsv() {
        PaymentAnalyticsDTO analytics = analyticsService.getAnalytics();
        StringBuilder csv = new StringBuilder();

        // Add headers
        csv.append("Metric,Value\n");

        // Revenue metrics
        csv.append(String.format("Total Revenue,$%.2f\n", analytics.getRevenue().getTotalRevenue()));
        csv.append(String.format("Monthly Revenue,$%.2f\n", analytics.getRevenue().getMonthlyRevenue()));
        csv.append(String.format("Weekly Revenue,$%.2f\n", analytics.getRevenue().getWeeklyRevenue()));
        csv.append(String.format("Average Order Value,$%.2f\n", analytics.getRevenue().getAverageOrderValue()));
        csv.append(String.format("Month over Month Growth,%.2f%%\n", analytics.getRevenue().getMonthOverMonthGrowth()));
        csv.append(String.format("Total Transactions,%d\n", analytics.getRevenue().getTotalTransactions()));

        // User metrics
        csv.append("\nUser Metrics\n");
        csv.append(String.format("Total Paying Users,%d\n", analytics.getUserMetrics().getTotalPayingUsers()));
        csv.append(String.format("New Paying Users,%d\n", analytics.getUserMetrics().getNewPayingUsers()));
        csv.append(String.format("Repeat Purchase Rate,%.2f%%\n", analytics.getUserMetrics().getRepeatPurchaseRate()));
        csv.append(String.format("Average Votes per User,%.2f\n", analytics.getUserMetrics().getAverageVotesPerUser()));

        // Package metrics
        csv.append("\nPackage Performance\n");
        csv.append("Package Name,Total Sales,Revenue,Percentage of Total,Votes Awarded\n");
        for (PaymentAnalyticsDTO.PackageMetrics pkg : analytics.getPackageMetrics()) {
            csv.append(String.format("%s,%d,$%.2f,%.2f%%,%d\n",
                pkg.getPackageName(),
                pkg.getTotalSales(),
                pkg.getRevenue(),
                pkg.getPercentageOfTotal(),
                pkg.getVotesAwarded()
            ));
        }

        return csv.toString().getBytes();
    }

    public byte[] exportToJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsBytes(analyticsService.getAnalytics());
        } catch (Exception e) {
            throw new RuntimeException("Failed to export analytics to JSON", e);
        }
    }

    private void createRevenueSheet(Sheet sheet, PaymentAnalyticsDTO analytics) {
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Metric");
        headerRow.createCell(1).setCellValue("Value");

        int rowNum = 1;
        createRow(sheet, rowNum++, "Total Revenue", String.format("$%.2f", analytics.getRevenue().getTotalRevenue()));
        createRow(sheet, rowNum++, "Monthly Revenue", String.format("$%.2f", analytics.getRevenue().getMonthlyRevenue()));
        createRow(sheet, rowNum++, "Weekly Revenue", String.format("$%.2f", analytics.getRevenue().getWeeklyRevenue()));
        createRow(sheet, rowNum++, "Average Order Value", String.format("$%.2f", analytics.getRevenue().getAverageOrderValue()));
        createRow(sheet, rowNum++, "Month over Month Growth", String.format("%.2f%%", analytics.getRevenue().getMonthOverMonthGrowth()));
        createRow(sheet, rowNum++, "Total Transactions", String.valueOf(analytics.getRevenue().getTotalTransactions()));

        autoSizeColumns(sheet);
    }

    private void createUserMetricsSheet(Sheet sheet, PaymentAnalyticsDTO analytics) {
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Metric");
        headerRow.createCell(1).setCellValue("Value");

        int rowNum = 1;
        createRow(sheet, rowNum++, "Total Paying Users", String.valueOf(analytics.getUserMetrics().getTotalPayingUsers()));
        createRow(sheet, rowNum++, "New Paying Users", String.valueOf(analytics.getUserMetrics().getNewPayingUsers()));
        createRow(sheet, rowNum++, "Repeat Purchase Rate", String.format("%.2f%%", analytics.getUserMetrics().getRepeatPurchaseRate()));
        createRow(sheet, rowNum++, "Average Votes per User", String.format("%.2f", analytics.getUserMetrics().getAverageVotesPerUser()));

        autoSizeColumns(sheet);
    }

    private void createPackageSheet(Sheet sheet, PaymentAnalyticsDTO analytics) {
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Package Name");
        headerRow.createCell(1).setCellValue("Total Sales");
        headerRow.createCell(2).setCellValue("Revenue");
        headerRow.createCell(3).setCellValue("Percentage of Total");
        headerRow.createCell(4).setCellValue("Votes Awarded");

        int rowNum = 1;
        for (PaymentAnalyticsDTO.PackageMetrics pkg : analytics.getPackageMetrics()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(pkg.getPackageName());
            row.createCell(1).setCellValue(pkg.getTotalSales());
            row.createCell(2).setCellValue(String.format("$%.2f", pkg.getRevenue()));
            row.createCell(3).setCellValue(String.format("%.2f%%", pkg.getPercentageOfTotal()));
            row.createCell(4).setCellValue(pkg.getVotesAwarded());
        }

        autoSizeColumns(sheet);
    }

    private void createPaymentMethodSheet(Sheet sheet, PaymentAnalyticsDTO analytics) {
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Payment Method");
        headerRow.createCell(1).setCellValue("Count");

        int rowNum = 1;
        for (Map.Entry<String, Long> entry : analytics.getPaymentMethodDistribution().entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
        }

        autoSizeColumns(sheet);
    }

    private void createTrendSheet(Sheet sheet, PaymentAnalyticsDTO analytics) {
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Date");
        headerRow.createCell(1).setCellValue("Revenue");
        headerRow.createCell(2).setCellValue("Transactions");
        headerRow.createCell(3).setCellValue("New Users");
        headerRow.createCell(4).setCellValue("Average Order Value");

        int rowNum = 1;
        for (PaymentAnalyticsDTO.TrendData trend : analytics.getRevenueTrend()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(trend.getDate());
            row.createCell(1).setCellValue(String.format("$%.2f", trend.getRevenue()));
            row.createCell(2).setCellValue(trend.getTransactions());
            row.createCell(3).setCellValue(trend.getNewUsers());
            row.createCell(4).setCellValue(String.format("$%.2f", trend.getAverageOrderValue()));
        }

        autoSizeColumns(sheet);
    }

    private void createRow(Sheet sheet, int rowNum, String metric, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(metric);
        row.createCell(1).setCellValue(value);
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < sheet.getRow(0).getLastCellNum(); i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
