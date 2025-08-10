package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.VotePackageRepository;
import com.owen.bethecoach.repositories.UserVotePackageRepository;
import com.owen.bethecoach.services.UserService;
import com.owen.bethecoach.services.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/vote-packages")
public class VotePackageController {

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Autowired
    private UserVotePackageRepository userVotePackageRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentService paymentService;

    @GetMapping
    public String showVotePackages(Model model) {
        List<VotePackage> packages = votePackageRepository.findByIsActiveTrue();
        model.addAttribute("packages", packages);
        
        // Get current user's packages
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            List<UserVotePackage> userPackages = userVotePackageRepository.findByUserId(currentUser.getId());
            model.addAttribute("userPackages", userPackages);
        }
        
        return "vote-packages/index";
    }

    @GetMapping("/{packageId}")
    public String showPackageDetails(@PathVariable Long packageId, Model model) {
        Optional<VotePackage> packageOpt = votePackageRepository.findById(packageId);
        if (packageOpt.isPresent()) {
            VotePackage votePackage = packageOpt.get();
            model.addAttribute("package", votePackage);
            
            // Get current user's package if exists
            User currentUser = userService.getCurrentUser();
            if (currentUser != null) {
                Optional<UserVotePackage> userPackage = userVotePackageRepository
                    .findByUserIdAndPackageId(currentUser.getId(), packageId);
                userPackage.ifPresent(up -> model.addAttribute("userPackage", up));
            }
            
            return "vote-packages/details";
        }
        return "redirect:/vote-packages";
    }

    @PostMapping("/{packageId}/purchase")
    @ResponseBody
    public ResponseEntity<?> purchasePackage(
            @PathVariable Long packageId,
            @RequestBody Map<String, String> request) {
        
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            Optional<VotePackage> packageOpt = votePackageRepository.findById(packageId);
            if (!packageOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Package not found"));
            }

            VotePackage votePackage = packageOpt.get();
            String paymentMethod = request.get("paymentMethod");
            String currency = request.get("currency", "USD");

            // Create payment transaction
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setUserId(currentUser.getId());
            transaction.setAmount(votePackage.getPriceUsd());
            transaction.setCurrency(currency);
            transaction.setPaymentMethod(paymentMethod);
            transaction.setStatus(PaymentTransaction.PaymentStatus.PENDING);
            transaction.setDescription("Vote Package: " + votePackage.getName());
            transaction.setCreatedAt(LocalDateTime.now());

            // Process payment
            boolean paymentSuccess = paymentService.processPayment(transaction);
            if (!paymentSuccess) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Payment failed"));
            }

            // Create user vote package
            UserVotePackage userVotePackage = new UserVotePackage();
            userVotePackage.setUserId(currentUser.getId());
            userVotePackage.setPackageId(packageId);
            userVotePackage.setCompleteLineupsRemaining(votePackage.getCompleteLineupVotes());
            userVotePackage.setDailyVotesRemaining(votePackage.getDailyVotesAfterComplete());
            userVotePackage.setDailyVoteExpiryDate(LocalDateTime.now().plusDays(votePackage.getDailyVoteDurationDays()));
            userVotePackage.setIsActive(true);
            userVotePackage.setPurchasedAt(LocalDateTime.now());

            userVotePackageRepository.save(userVotePackage);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Package purchased successfully!");
            response.put("packageId", packageId);
            response.put("completeLineupsRemaining", votePackage.getCompleteLineupVotes());
            response.put("dailyVotesRemaining", votePackage.getDailyVotesAfterComplete());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Purchase failed: " + e.getMessage()));
        }
    }

    @GetMapping("/my-packages")
    public String showMyPackages(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<UserVotePackage> userPackages = userVotePackageRepository.findByUserIdAndIsActiveTrue(currentUser.getId());
        model.addAttribute("userPackages", userPackages);
        
        // Get package details for each user package
        Map<Long, VotePackage> packageDetails = new HashMap<>();
        for (UserVotePackage userPackage : userPackages) {
            Optional<VotePackage> packageOpt = votePackageRepository.findById(userPackage.getPackageId());
            packageOpt.ifPresent(pkg -> packageDetails.put(userPackage.getId(), pkg));
        }
        model.addAttribute("packageDetails", packageDetails);
        
        return "vote-packages/my-packages";
    }

    @PostMapping("/{userPackageId}/use-complete-lineup")
    @ResponseBody
    public ResponseEntity<?> useCompleteLineup(@PathVariable Long userPackageId) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            Optional<UserVotePackage> userPackageOpt = userVotePackageRepository.findById(userPackageId);
            if (!userPackageOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Package not found"));
            }

            UserVotePackage userPackage = userPackageOpt.get();
            if (!userPackage.getUserId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Unauthorized"));
            }

            if (userPackage.getCompleteLineupsRemaining() <= 0) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "No complete lineups remaining"));
            }

            // Decrement complete lineups
            userPackage.setCompleteLineupsRemaining(userPackage.getCompleteLineupsRemaining() - 1);
            userVotePackageRepository.save(userPackage);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Complete lineup vote used successfully");
            response.put("remainingLineups", userPackage.getCompleteLineupsRemaining());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to use complete lineup"));
        }
    }

    @PostMapping("/{userPackageId}/use-daily-vote")
    @ResponseBody
    public ResponseEntity<?> useDailyVote(@PathVariable Long userPackageId) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            Optional<UserVotePackage> userPackageOpt = userVotePackageRepository.findById(userPackageId);
            if (!userPackageOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Package not found"));
            }

            UserVotePackage userPackage = userPackageOpt.get();
            if (!userPackage.getUserId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Unauthorized"));
            }

            if (userPackage.getDailyVotesRemaining() <= 0) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "No daily votes remaining"));
            }

            if (userPackage.getDailyVoteExpiryDate() != null && 
                userPackage.getDailyVoteExpiryDate().isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Daily votes have expired"));
            }

            // Decrement daily votes
            userPackage.setDailyVotesRemaining(userPackage.getDailyVotesRemaining() - 1);
            userVotePackageRepository.save(userPackage);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Daily vote used successfully");
            response.put("remainingDailyVotes", userPackage.getDailyVotesRemaining());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to use daily vote"));
        }
    }

    @GetMapping("/silver")
    public String showSilverPackage(Model model) {
        return showPackageByName("SILVER", model);
    }

    @GetMapping("/gold")
    public String showGoldPackage(Model model) {
        return showPackageByName("GOLD", model);
    }

    @GetMapping("/platinum")
    public String showPlatinumPackage(Model model) {
        return showPackageByName("PLATINUM", model);
    }

    private String showPackageByName(String packageName, Model model) {
        Optional<VotePackage> packageOpt = votePackageRepository.findByName(VotePackage.PackageName.valueOf(packageName));
        if (packageOpt.isPresent()) {
            return showPackageDetails(packageOpt.get().getId(), model);
        }
        return "redirect:/vote-packages";
    }
} 