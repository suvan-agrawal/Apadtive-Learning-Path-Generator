package com.suvan.adaptivelearning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "concept_mastery",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "concept_id"}))
public class ConceptMastery {

    public static final double MASTERY_THRESHOLD = 0.95;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concept_id")
    private Concept concept;

    @Column(name = "p_known", nullable = false)
    private double pKnown;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "correct_answers", nullable = false)
    private int correctAnswers;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ConceptMastery() { }

    public ConceptMastery(AppUser user, Concept concept) {
        this.user = user;
        this.concept = concept;
        this.pKnown = concept.getPInit();   // start from the concept's prior
    }

    public void recordAnswer(double newPKnown, boolean correct) {
        this.pKnown = newPKnown;
        this.attempts++;
        if (correct) this.correctAnswers++;
    }

    public boolean isMastered() {
        return pKnown >= MASTERY_THRESHOLD;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    public Concept getConcept() {
        return concept;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public double getPKnown() {
        return pKnown;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setConcept(Concept concept) {
        this.concept = concept;
    }

    // getters only
}