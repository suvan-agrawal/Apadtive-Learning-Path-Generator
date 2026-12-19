package com.suvan.adaptivelearning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "attempts")
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "selected_option", nullable = false, length = 1)
    private String selectedOption;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(name = "p_known_before", nullable = false)
    private double pKnownBefore;

    @Column(name = "p_known_after", nullable = false)
    private double pKnownAfter;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Attempt() { }

    public Attempt(AppUser user, Question question, String selectedOption,
                   boolean correct, double pKnownBefore, double pKnownAfter) {
        this.user = user;
        this.question = question;
        this.selectedOption = selectedOption;
        this.correct = correct;
        this.pKnownBefore = pKnownBefore;
        this.pKnownAfter = pKnownAfter;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    // getters only (the boolean getter is isCorrect())
}