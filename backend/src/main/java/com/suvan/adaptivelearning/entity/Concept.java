package com.suvan.adaptivelearning.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "concepts")
public class Concept {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "domain_id")
    private Domain domain;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private int difficulty;

    @Column(name = "p_init",  nullable = false) private double pInit;
    @Column(name = "p_learn", nullable = false) private double pLearn;
    @Column(name = "p_slip",  nullable = false) private double pSlip;
    @Column(name = "p_guess", nullable = false) private double pGuess;

    @ManyToMany
    @JoinTable(
        name = "concept_prerequisites",
        joinColumns = @JoinColumn(name = "concept_id"),
        inverseJoinColumns = @JoinColumn(name = "prerequisite_id"))
    private Set<Concept> prerequisites = new HashSet<>();

    protected Concept() { }

    public Concept(Domain domain, String name, String description, int difficulty) {
        this.domain = domain;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.pInit = 0.3;  this.pLearn = 0.1;
        this.pSlip = 0.1;  this.pGuess = 0.2;
    }

    public void addPrerequisite(Concept prerequisite) {
        this.prerequisites.add(prerequisite);
    }

    // getters only
    public double getPInit() { return pInit; }

    public void setpInit(double pInit) {
        this.pInit = pInit;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public double getpInit() {
        return pInit;
    }

    public Set<Concept> getPrerequisites() {
        return prerequisites;
    }

    public void setName(String name) {
        this.name = name;
    }
}