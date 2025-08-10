package com.owen.bethecoach.models;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(nullable = false)
    private Boolean passed = false;

    private Integer votesEarned;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<QuestionResponse> responses = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
    }

    @Data
    @Entity
    @Table(name = "question_responses")
    public static class QuestionResponse {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "attempt_id", nullable = false)
        private QuizAttempt attempt;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "question_id", nullable = false)
        private QuizQuestion question;

        @ElementCollection
        @CollectionTable(name = "question_response_answers")
        private List<String> userAnswers = new ArrayList<>();

        @Column(nullable = false)
        private Boolean correct;

        private Integer pointsEarned;

        private Long timeSpent; // in seconds

        @ElementCollection
        @CollectionTable(name = "question_response_match_pairs")
        private List<MatchPairResponse> matchPairResponses = new ArrayList<>();

        @ElementCollection
        @CollectionTable(name = "question_response_sequence")
        @OrderColumn(name = "sequence_order")
        private List<String> sequenceResponse = new ArrayList<>();
    }

    @Embeddable
    @Data
    public static class MatchPairResponse {
        private String leftChoice;
        private String rightChoice;
    }
}
