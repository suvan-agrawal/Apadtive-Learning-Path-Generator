package com.suvan.adaptivelearning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concept_id")
    private Concept concept;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionLevel level;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "option_a", nullable = false, columnDefinition = "TEXT") private String optionA;
    @Column(name = "option_b", nullable = false, columnDefinition = "TEXT") private String optionB;
    @Column(name = "option_c", nullable = false, columnDefinition = "TEXT") private String optionC;
    @Column(name = "option_d", nullable = false, columnDefinition = "TEXT") private String optionD;

    @Column(name = "correct_option", nullable = false, length = 1)
    private String correctOption;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Question() { }

    public Question(Concept concept, QuestionLevel level, String questionText,
                    String optionA, String optionB, String optionC, String optionD,
                    String correctOption, String explanation) {
        this.concept = concept;
        this.level = level;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.explanation = explanation;
    }

    public boolean isCorrectAnswer(String selectedOption) {
        return correctOption.equalsIgnoreCase(selectedOption);
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    // getters only
}