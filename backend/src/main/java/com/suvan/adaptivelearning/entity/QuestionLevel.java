package com.suvan.adaptivelearning.entity;

public enum QuestionLevel {
    BASIC, APPLIED, ADVANCED;

    public static QuestionLevel forPKnown(double pKnown) {
        if (pKnown < 0.4) return BASIC;
        if (pKnown < 0.7) return APPLIED;
        return ADVANCED;
    }
}