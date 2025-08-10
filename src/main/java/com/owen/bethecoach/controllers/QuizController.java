package com.owen.bethecoach.controllers;

import com.owen.bethecoach.exceptions.InvalidQuizAttemptException;
import com.owen.bethecoach.exceptions.QuizNotFoundException;
import com.owen.bethecoach.exceptions.ResourceNotFoundException;
import com.owen.bethecoach.models.*;
import com.owen.bethecoach.services.QuizService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/quizzes")
public class QuizController {

    private static final Logger logger = LoggerFactory.getLogger(QuizController.class);

    @Autowired
    private QuizService quizService;

    @GetMapping
    public String listQuizzes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String team,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer difficulty,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            if (page < 0 || size <= 0) {
                redirectAttributes.addFlashAttribute("error", "Invalid pagination parameters");
                return "redirect:/quizzes";
            }

            Page<Quiz> quizzes;
            if (team != null && !team.trim().isEmpty()) {
                quizzes = quizService.getQuizzesByTeam(team, PageRequest.of(page, size));
            } else if (category != null && !category.trim().isEmpty()) {
                quizzes = quizService.getQuizzesByCategory(category, PageRequest.of(page, size));
            } else if (difficulty != null && difficulty >= 1 && difficulty <= 5) {
                quizzes = quizService.getQuizzesByDifficulty(difficulty, PageRequest.of(page, size));
            } else {
                quizzes = quizService.getActiveQuizzes(PageRequest.of(page, size));
            }

            if (quizzes.isEmpty() && page > 0) {
                return "redirect:/quizzes?page=0";
            }

            model.addAttribute("quizzes", quizzes);
            model.addAttribute("currentTeam", team);
            model.addAttribute("currentCategory", category);
            model.addAttribute("currentDifficulty", difficulty);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", quizzes.getTotalPages());

            return "quiz/list";

        } catch (Exception e) {
            logger.error("Error listing quizzes", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading quizzes");
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/{quizId}")
    public String viewQuiz(
            @PathVariable Long quizId,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            Quiz quiz = quizService.getQuizById(quizId);
            QuizService.QuizStatistics stats = quizService.getQuizStatistics(quizId);

            model.addAttribute("quiz", quiz);
            model.addAttribute("stats", stats);
            return "quiz/view";

        } catch (QuizNotFoundException e) {
            logger.warn("Quiz not found: {}", quizId);
            redirectAttributes.addFlashAttribute("error", "Quiz not found");
            return "redirect:/quizzes";
        } catch (Exception e) {
            logger.error("Error viewing quiz", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading the quiz");
            return "redirect:/quizzes";
        }
    }

    @PostMapping("/{quizId}/start")
    @ResponseBody
    public ResponseEntity<?> startQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal User user) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (user == null) {
                response.put("error", "User not authenticated");
                return ResponseEntity.unauthorized().body(response);
            }

            QuizAttempt attempt = quizService.startQuiz(quizId, user);
            
            response.put("success", true);
            response.put("attemptId", attempt.getId());
            response.put("redirectUrl", "/quizzes/attempt/" + attempt.getId());
            return ResponseEntity.ok(response);

        } catch (QuizNotFoundException e) {
            response.put("error", "Quiz not found");
            return ResponseEntity.notFound().body(response);
        } catch (Exception e) {
            logger.error("Error starting quiz", e);
            response.put("error", "An error occurred while starting the quiz");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/attempt/{attemptId}")
    public String takeQuiz(
            @PathVariable Long attemptId,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            QuizAttempt attempt = quizService.getAttemptById(attemptId);
            
            if (attempt.isCompleted()) {
                redirectAttributes.addFlashAttribute("error", "This quiz attempt has already been completed");
                return "redirect:/quizzes/result/" + attemptId;
            }

            model.addAttribute("attempt", attempt);
            model.addAttribute("quiz", attempt.getQuiz());
            return "quiz/take";

        } catch (ResourceNotFoundException e) {
            logger.warn("Quiz attempt not found: {}", attemptId);
            redirectAttributes.addFlashAttribute("error", "Quiz attempt not found");
            return "redirect:/quizzes";
        } catch (Exception e) {
            logger.error("Error taking quiz", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading the quiz");
            return "redirect:/quizzes";
        }
    }

    @PostMapping("/attempt/{attemptId}/submit")
    @ResponseBody
    public ResponseEntity<?> submitQuiz(
            @PathVariable Long attemptId,
            @Valid @RequestBody List<QuizAttempt.QuestionResponse> responses,
            BindingResult bindingResult,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("error", "User not authenticated");
                return ResponseEntity.unauthorized().body(response);
            }

            if (bindingResult.hasErrors()) {
                response.put("error", "Invalid response format");
                response.put("details", bindingResult.getAllErrors());
                return ResponseEntity.badRequest().body(response);
            }

            QuizAttempt attempt = quizService.submitQuizAttempt(attemptId, responses);
            
            response.put("success", true);
            response.put("score", attempt.getScore());
            response.put("redirectUrl", "/quizzes/result/" + attempt.getId());
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            response.put("error", "Quiz attempt not found");
            return ResponseEntity.notFound().body(response);
        } catch (InvalidQuizAttemptException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error submitting quiz", e);
            response.put("error", "An error occurred while submitting the quiz");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/result/{attemptId}")
    public String quizResult(
            @PathVariable Long attemptId,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            QuizAttempt attempt = quizService.getAttemptById(attemptId);
            
            if (!attempt.isCompleted()) {
                redirectAttributes.addFlashAttribute("error", "This quiz attempt has not been completed");
                return "redirect:/quizzes/attempt/" + attemptId;
            }

            model.addAttribute("attempt", attempt);
            model.addAttribute("quiz", attempt.getQuiz());
            return "quiz/result";

        } catch (ResourceNotFoundException e) {
            logger.warn("Quiz attempt not found: {}", attemptId);
            redirectAttributes.addFlashAttribute("error", "Quiz attempt not found");
            return "redirect:/quizzes";
        } catch (Exception e) {
            logger.error("Error viewing quiz result", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading the quiz result");
            return "redirect:/quizzes";
        }
    }

    @GetMapping("/{quizId}/leaderboard")
    public String quizLeaderboard(
            @PathVariable Long quizId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            if (page < 0 || size <= 0) {
                redirectAttributes.addFlashAttribute("error", "Invalid pagination parameters");
                return "redirect:/quizzes/" + quizId + "/leaderboard";
            }

            Page<QuizAttempt> topScores = quizService.getTopScores(quizId, PageRequest.of(page, size));
            
            model.addAttribute("topScores", topScores);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", topScores.getTotalPages());
            return "quiz/leaderboard";

        } catch (QuizNotFoundException e) {
            logger.warn("Quiz not found: {}", quizId);
            redirectAttributes.addFlashAttribute("error", "Quiz not found");
            return "redirect:/quizzes";
        } catch (Exception e) {
            logger.error("Error viewing leaderboard", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading the leaderboard");
            return "redirect:/quizzes";
        }
    }

    @GetMapping("/my-attempts")
    public String userAttempts(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            if (user == null) {
                return "redirect:/login";
            }

            if (page < 0 || size <= 0) {
                redirectAttributes.addFlashAttribute("error", "Invalid pagination parameters");
                return "redirect:/quizzes/my-attempts";
            }

            Page<QuizAttempt> attempts = quizService.getUserAttempts(user.getId(), PageRequest.of(page, size));
            
            model.addAttribute("attempts", attempts);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", attempts.getTotalPages());
            return "quiz/my-attempts";

        } catch (Exception e) {
            logger.error("Error viewing user attempts", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading your quiz attempts");
            return "redirect:/dashboard";
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        logger.error("Unhandled exception in QuizController", e);
        Map<String, Object> response = new HashMap<>();
        response.put("error", "An unexpected error occurred");
        return ResponseEntity.internalServerError().body(response);
    }
}
