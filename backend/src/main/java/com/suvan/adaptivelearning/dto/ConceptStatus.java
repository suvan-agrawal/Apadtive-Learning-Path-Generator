package com.suvan.adaptivelearning.dto;

public enum ConceptStatus {
    LOCKED,      // a prerequisite is not mastered yet   (grey in the UI)
    AVAILABLE,   // unlocked, student hasn't started     (blue)
    LEARNING,    // unlocked, at least one answer given  (amber)
    MASTERED     // p_known >= 0.95                      (green)
}