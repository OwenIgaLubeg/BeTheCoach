package com.owen.bethecoach.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    @GetMapping("/vote")
    public String votePage(Model model) {
        return "vote";
    }

    @GetMapping("/promo")
    public String promoCodePage(Model model) {
        return "promo";
    }

    @GetMapping("/rankings")
    public String rankingsPage(Model model) {
        return "rankings";
    }

    @GetMapping("/quiz")
    public String quizPage(Model model) {
        return "quiz";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        return "register";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        return "login";
    }
}
