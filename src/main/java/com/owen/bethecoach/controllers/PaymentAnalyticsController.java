package com.owen.bethecoach.controllers;

import com.owen.bethecoach.dto.PaymentAnalyticsDTO;
import com.owen.bethecoach.services.PaymentAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class PaymentAnalyticsController {

    @Autowired
    private PaymentAnalyticsService analyticsService;

    @GetMapping
    public String showAnalytics(Model model) {
        PaymentAnalyticsDTO analytics = analyticsService.getAnalytics();
        model.addAttribute("analytics", analytics);
        return "payment-analytics";
    }

    @GetMapping("/data")
    @ResponseBody
    public PaymentAnalyticsDTO getAnalyticsData() {
        return analyticsService.getAnalytics();
    }
}
