package com.owen.bethecoach.models;

import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false)
    private String questionText;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private QuestionType questionType;

    @ElementCollection
    @CollectionTable(name = "quiz_question_options")
    private List<String> options = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "quiz_question_correct_answers")
    private List<String> correctAnswers = new ArrayList<>();

    @Column(nullable = false)
    private Integer points;

    private String explanation;

    private String imageUrl;

    @Column(nullable = false)
    private Integer timeLimit; // in seconds, for time-based questions

    public enum QuestionType {
        MULTIPLE_CHOICE,
        MULTIPLE_ANSWER,
        TRUE_FALSE,
        MATCH_PAIRS,
        SEQUENCE,
        FILL_BLANK
    }

    @ElementCollection
    @CollectionTable(name = "quiz_question_match_pairs")
    private List<MatchPair> matchPairs = new ArrayList<>();

    @Embeddable
    @Data
    public static class MatchPair {
        private String left;
        private String right;
    }

    @ElementCollection
    @CollectionTable(name = "quiz_question_sequence_items")
    @OrderColumn(name = "sequence_order")
    private List<String> sequenceItems = new ArrayList<>();
}
