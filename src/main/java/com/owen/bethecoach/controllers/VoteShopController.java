package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.PaymentTransaction;
import com.owen.bethecoach.models.VotePackage;
import com.owen.bethecoach.repositories.VotePackageRepository;
import com.owen.bethecoach.services.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/shop")
public class VoteShopController {

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Autowired
    private PaymentService paymentService;

    @GetMapping
    public String showShop(Model model) {
        List<VotePackage> packages = votePackageRepository.findByIsActiveTrue();
        model.addAttribute("packages", packages);
        return "vote-shop";
    }

    @PostMapping("/purchase/card")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> initiateCardPayment(
            @RequestParam Long packageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getUserId(userDetails);
        PaymentTransaction transaction = paymentService.initiateCardPayment(userId, packageId);
        
        return ResponseEntity.ok(Map.of(
            "transactionId", transaction.getTransactionId(),
            "amount", transaction.getAmount()
        ));
    }

    @PostMapping("/purchase/mobile")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> initiateMobilePayment(
            @RequestParam Long packageId,
            @RequestParam String phoneNumber,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getUserId(userDetails);
        PaymentTransaction transaction = paymentService.initiateMobileMoneyPayment(
            userId, packageId, phoneNumber);
        
        return ResponseEntity.ok(Map.of(
            "transactionId", transaction.getTransactionId(),
            "amount", transaction.getAmount()
        ));
    }

    @GetMapping("/payment/status/{transactionId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkPaymentStatus(
            @PathVariable String transactionId) {
        
        Map<String, Object> status = paymentService.getPaymentStatus(transactionId);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/webhook")
    @ResponseBody
    public ResponseEntity<String> handleWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader("X-Webhook-Signature") String signature) {
        
        // Verify webhook signature
        // Process payment status update
        String paymentId = (String) payload.get("payment_id");
        String status = (String) payload.get("status");
        
        paymentService.handlePaymentWebhook(paymentId, status);
        
        return ResponseEntity.ok("Webhook processed");
    }

    private Long getUserId(UserDetails userDetails) {
        // Implementation depends on your UserDetails implementation
        return 1L; // Replace with actual user ID retrieval
    }
}
