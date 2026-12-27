package com.suvan.adaptivelearning.service;

import com.suvan.adaptivelearning.dto.ConceptStatus;
import com.suvan.adaptivelearning.dto.PathNode;
import com.suvan.adaptivelearning.entity.Concept;
import com.suvan.adaptivelearning.entity.ConceptMastery;
import com.suvan.adaptivelearning.exception.ResourceNotFoundException;
import com.suvan.adaptivelearning.repository.ConceptMasteryRepository;
import com.suvan.adaptivelearning.repository.ConceptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LearningPathService {

    private final ConceptRepository conceptRepository;
    private final ConceptMasteryRepository masteryRepository;

    public LearningPathService(ConceptRepository conceptRepository,
                               ConceptMasteryRepository masteryRepository) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
    }

    @Transactional(readOnly = true)
    public List<PathNode> getPath(String domainSlug, Long userId) {
        // Query 1: every concept in the domain, with its prerequisites (JOIN FETCH)
        List<Concept> concepts = conceptRepository.findAllWithPrerequisitesByDomainSlug(domainSlug);
        if (concepts.isEmpty()) {
            throw new ResourceNotFoundException("No concepts found for domain: " + domainSlug);
        }

        Map<Long, Concept> conceptsById = concepts.stream()
                .collect(Collectors.toMap(Concept::getId, Function.identity()));

        // Entities -> plain ids, so KnowledgeGraph knows nothing about JPA
        Map<Long, Set<Long>> edges = new HashMap<>();
        for (Concept concept : concepts) {
            edges.put(concept.getId(), concept.getPrerequisites().stream()
                    .map(Concept::getId)
                    .collect(Collectors.toSet()));
        }
        KnowledgeGraph graph = new KnowledgeGraph(edges);

        // Query 2: this student's mastery rows (concept loaded together, no N+1)
        Map<Long, ConceptMastery> masteryByConceptId = masteryRepository
                .findByUserIdWithConcept(userId).stream()
                .filter(m -> conceptsById.containsKey(m.getConcept().getId()))
                .collect(Collectors.toMap(m -> m.getConcept().getId(), Function.identity()));

        Set<Long> mastered = masteryByConceptId.entrySet().stream()
                .filter(entry -> entry.getValue().isMastered())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return graph.topologicalOrder().stream()
                .map(id -> toNode(conceptsById.get(id), masteryByConceptId.get(id), graph, mastered))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<PathNode> getNextConcept(String domainSlug, Long userId) {
        return getPath(domainSlug, userId).stream()
                .filter(node -> node.status() == ConceptStatus.AVAILABLE
                             || node.status() == ConceptStatus.LEARNING)
                .findFirst();
    }

    private PathNode toNode(Concept concept, ConceptMastery mastery,
                            KnowledgeGraph graph, Set<Long> mastered) {
        ConceptStatus status;
        if (mastered.contains(concept.getId())) {
            status = ConceptStatus.MASTERED;
        } else if (!graph.isUnlocked(concept.getId(), mastered)) {
            status = ConceptStatus.LOCKED;
        } else if (mastery != null && mastery.getAttempts() > 0) {
            status = ConceptStatus.LEARNING;
        } else {
            status = ConceptStatus.AVAILABLE;
        }

        double pKnown = (mastery != null) ? mastery.getPKnown() : concept.getPInit();
        List<Long> prerequisiteIds = concept.getPrerequisites().stream()
                .map(Concept::getId).sorted().toList();

        return new PathNode(concept.getId(), concept.getName(), concept.getDescription(),
                concept.getDifficulty(), pKnown, status, prerequisiteIds);
    }
}