package com.suvan.adaptivelearning.dto;

import java.util.List;

public record PathNode(
        Long conceptId,
        String name,
        String description,
        int difficulty,
        double pKnown,
        ConceptStatus status,
        List<Long> prerequisiteIds) { }