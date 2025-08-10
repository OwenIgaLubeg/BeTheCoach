package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.PromoCode;
import com.owen.bethecoach.services.PromoCodeService;
import com.owen.bethecoach.services.PromoCodeService.RedeemResult;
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
@RequestMapping("/promo")
public class PromoCodeController {

    @Autowired
    private PromoCodeService promoCodeService;

    @GetMapping
    public String showPromoPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<PromoCode> activeCodes = promoCodeService.getActivePromoCodes();
        model.addAttribute("promoCodes", activeCodes);
        return "promo";
    }

    @PostMapping("/redeem")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> redeemCode(
            @RequestParam String code,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getUserId(userDetails);
        RedeemResult result = promoCodeService.redeemCode(userId, code);

        return ResponseEntity.ok(Map.of(
            "success", result.isSuccess(),
            "message", result.getMessage()
        ));
    }

    @GetMapping("/validate")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> validateCode(@RequestParam String code) {
        boolean isValid = promoCodeService.isValidPromoCode(code);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }

    private Long getUserId(UserDetails userDetails) {
        // Implementation depends on your UserDetails implementation
        return 1L; // Replace with actual user ID retrieval
    }
}
