package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.QuizRepository;
import com.owen.bethecoach.repositories.QuizAttemptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository attemptRepository;

    @Autowired
    private RankingService rankingService;

    public Page<Quiz> getActiveQuizzes(Pageable pageable) {
        return quizRepository.findByIsActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(
            LocalDateTime.now(), pageable);
    }

    public Page<Quiz> getQuizzesByTeam(String team, Pageable pageable) {
        return quizRepository.findActiveQuizzesByTeam(team, LocalDateTime.now(), pageable);
    }

    public Page<Quiz> getQuizzesByCategory(String category, Pageable pageable) {
        return quizRepository.findActiveQuizzesByCategory(category, LocalDateTime.now(), pageable);
    }

    public Page<Quiz> getQuizzesByDifficulty(Integer level, Pageable pageable) {
        return quizRepository.findActiveQuizzesByDifficulty(level, LocalDateTime.now(), pageable);
    }

    @Transactional
    public QuizAttempt startQuiz(Long quizId, User user) {
        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (quiz.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Quiz has expired");
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setScore(0);
        return attemptRepository.save(attempt);
    }

    @Transactional
    public QuizAttempt submitQuizAttempt(Long attemptId, List<QuizAttempt.QuestionResponse> responses) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
            .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (attempt.getCompleted()) {
            throw new RuntimeException("Quiz attempt already completed");
        }

        // Calculate time spent
        Duration timeSpent = Duration.between(attempt.getStartTime(), LocalDateTime.now());
        if (timeSpent.toMinutes() > attempt.getQuiz().getTimeLimit()) {
            throw new RuntimeException("Time limit exceeded");
        }

        int totalScore = 0;
        for (QuizAttempt.QuestionResponse response : responses) {
            totalScore += evaluateResponse(response);
            response.setAttempt(attempt);
        }

        attempt.setResponses(responses);
        attempt.setScore(totalScore);
        attempt.setCompleted(true);
        attempt.setEndTime(LocalDateTime.now());
        attempt.setPassed(totalScore >= attempt.getQuiz().getPassingScore());

        // Award votes if passed
        if (attempt.getPassed()) {
            int votesEarned = calculateVotesEarned(attempt);
            attempt.setVotesEarned(votesEarned);
            rankingService.updateUserRanking(attempt.getUser().getId(), votesEarned);
        }

        return attemptRepository.save(attempt);
    }

    private int evaluateResponse(QuizAttempt.QuestionResponse response) {
        QuizQuestion question = response.getQuestion();
        boolean isCorrect = false;

        switch (question.getQuestionType()) {
            case MULTIPLE_CHOICE:
            case TRUE_FALSE:
                isCorrect = evaluateSimpleChoice(response.getUserAnswers(), question.getCorrectAnswers());
                break;
            case MULTIPLE_ANSWER:
                isCorrect = evaluateMultipleAnswer(response.getUserAnswers(), question.getCorrectAnswers());
                break;
            case MATCH_PAIRS:
                isCorrect = evaluateMatchPairs(response.getMatchPairResponses(), question.getMatchPairs());
                break;
            case SEQUENCE:
                isCorrect = evaluateSequence(response.getSequenceResponse(), question.getSequenceItems());
                break;
            case FILL_BLANK:
                isCorrect = evaluateFillBlank(response.getUserAnswers(), question.getCorrectAnswers());
                break;
        }

        response.setCorrect(isCorrect);
        return isCorrect ? question.getPoints() : 0;
    }

    private boolean evaluateSimpleChoice(List<String> userAnswers, List<String> correctAnswers) {
        return userAnswers.size() == 1 && userAnswers.get(0).equals(correctAnswers.get(0));
    }

    private boolean evaluateMultipleAnswer(List<String> userAnswers, List<String> correctAnswers) {
        return userAnswers.size() == correctAnswers.size() && 
               userAnswers.containsAll(correctAnswers);
    }

    private boolean evaluateMatchPairs(
            List<QuizAttempt.MatchPairResponse> userPairs,
            List<QuizQuestion.MatchPair> correctPairs) {
        if (userPairs.size() != correctPairs.size()) return false;
        
        for (int i = 0; i < userPairs.size(); i++) {
            QuizAttempt.MatchPairResponse userPair = userPairs.get(i);
            QuizQuestion.MatchPair correctPair = correctPairs.get(i);
            if (!userPair.getLeftChoice().equals(correctPair.getLeft()) ||
                !userPair.getRightChoice().equals(correctPair.getRight())) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluateSequence(List<String> userSequence, List<String> correctSequence) {
        return userSequence.equals(correctSequence);
    }

    private boolean evaluateFillBlank(List<String> userAnswers, List<String> correctAnswers) {
        if (userAnswers.size() != correctAnswers.size()) return false;
        
        for (int i = 0; i < userAnswers.size(); i++) {
            if (!userAnswers.get(i).trim().equalsIgnoreCase(correctAnswers.get(i).trim())) {
                return false;
            }
        }
        return true;
    }

    private int calculateVotesEarned(QuizAttempt attempt) {
        Quiz quiz = attempt.getQuiz();
        double scorePercentage = (double) attempt.getScore() / quiz.getMaxScore();
        int baseVotes = quiz.getVoteReward();
        
        // Bonus votes for high scores
        if (scorePercentage >= 0.9) { // 90% or higher
            return (int) (baseVotes * 1.5);
        } else if (scorePercentage >= 0.8) { // 80-89%
            return (int) (baseVotes * 1.25);
        } else if (scorePercentage >= 0.7) { // 70-79%
            return (int) (baseVotes * 1.1);
        }
        
        return baseVotes;
    }

    public QuizStatistics getQuizStatistics(Long quizId) {
        QuizStatistics stats = new QuizStatistics();
        stats.setTotalAttempts(attemptRepository.countTotalAttempts(quizId));
        stats.setPassedAttempts(attemptRepository.countPassedAttempts(quizId));
        stats.setAverageScore(attemptRepository.getAverageScore(quizId));
        stats.setUniqueParticipants(attemptRepository.countUniqueParticipants(quizId));
        return stats;
    }

    public Page<QuizAttempt> getTopScores(Long quizId, Pageable pageable) {
        return attemptRepository.findTopScores(quizId, pageable);
    }

    public Page<QuizAttempt> getUserAttempts(Long userId, Pageable pageable) {
        return attemptRepository.findByUserIdOrderByStartTimeDesc(userId, pageable);
    }

    @Data
    public static class QuizStatistics {
        private long totalAttempts;
        private long passedAttempts;
        private Double averageScore;
        private long uniqueParticipants;
    }
}
