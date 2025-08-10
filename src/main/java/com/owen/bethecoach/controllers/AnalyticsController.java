package com.owen.bethecoach.controllers;

import com.owen.bethecoach.dto.VoteAnalyticsDTO;
import com.owen.bethecoach.exceptions.ResourceNotFoundException;
import com.owen.bethecoach.services.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/analytics")
@PreAuthorize("hasRole('ADMIN')")  // Restrict to admin users
public class AnalyticsController {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsController.class);

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping
    public String showAnalytics(
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            VoteAnalyticsDTO analytics = analyticsService.getVoteAnalytics();
            
            model.addAttribute("analytics", analytics);
            model.addAttribute("lastUpdated", LocalDateTime.now());
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);
            
            return "analytics";

        } catch (ResourceNotFoundException e) {
            logger.warn("Analytics data not found", e);
            redirectAttributes.addFlashAttribute("error", "Analytics data is not available");
            return "redirect:/dashboard";
        } catch (Exception e) {
            logger.error("Error retrieving analytics", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading analytics");
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/data")
    @ResponseBody
    public ResponseEntity<?> getAnalyticsData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("error", "User not authenticated");
                return ResponseEntity.unauthorized().body(response);
            }

            VoteAnalyticsDTO analytics = analyticsService.getVoteAnalytics();
            
            response.put("success", true);
            response.put("data", analytics);
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            logger.warn("Analytics data not found", e);
            response.put("error", "Analytics data is not available");
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error retrieving analytics data", e);
            response.put("error", "An error occurred while fetching analytics data");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        logger.error("Unhandled exception in AnalyticsController", e);
        Map<String, Object> response = new HashMap<>();
        response.put("error", "An unexpected error occurred");
        return ResponseEntity.internalServerError().body(response);
    }
}
