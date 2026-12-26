package com.suvan.adaptivelearning.service;

import java.util.*;

public class KnowledgeGraph {

    // concept id -> ids of the concepts it REQUIRES
    private final Map<Long, Set<Long>> prerequisites = new TreeMap<>();
    // concept id -> ids of the concepts that REQUIRE it (the reverse edges)
    private final Map<Long, Set<Long>> dependents = new TreeMap<>();

    public KnowledgeGraph(Map<Long, ? extends Collection<Long>> prerequisiteMap) {
        for (var entry : prerequisiteMap.entrySet()) {
            Long concept = entry.getKey();
            prerequisites.computeIfAbsent(concept, k -> new TreeSet<>());
            dependents.computeIfAbsent(concept, k -> new TreeSet<>());

            for (Long prereq : entry.getValue()) {
                prerequisites.get(concept).add(prereq);
                prerequisites.computeIfAbsent(prereq, k -> new TreeSet<>());
                dependents.computeIfAbsent(prereq, k -> new TreeSet<>()).add(concept);
            }
        }
    }

    /** A valid learning order: every concept appears after all its prerequisites. */
    public List<Long> topologicalOrder() {
        Map<Long, Integer> waitingFor = new HashMap<>();
        Deque<Long> ready = new ArrayDeque<>();

        for (Long id : prerequisites.keySet()) {
            int count = prerequisites.get(id).size();
            waitingFor.put(id, count);
            if (count == 0) {
                ready.add(id);
            }
        }

        List<Long> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            Long current = ready.poll();
            order.add(current);
            for (Long next : dependents.get(current)) {
                int left = waitingFor.merge(next, -1, Integer::sum);
                if (left == 0) {
                    ready.add(next);
                }
            }
        }

        if (order.size() != prerequisites.size()) {
            throw new IllegalStateException("Cycle detected in prerequisite graph");
        }
        return order;
    }

    /** True when every prerequisite of this concept is mastered. */
    public boolean isUnlocked(Long conceptId, Set<Long> mastered) {
        return mastered.containsAll(prerequisites.getOrDefault(conceptId, Set.of()));
    }

    /** Concepts the student can study now: unlocked and not yet mastered, in learning order. */
    public List<Long> unlockedConcepts(Set<Long> mastered) {
        return topologicalOrder().stream()
                .filter(id -> !mastered.contains(id))
                .filter(id -> isUnlocked(id, mastered))
                .toList();
    }

    /** The single best concept to study next, or empty when everything is mastered. */
    public Optional<Long> nextConcept(Set<Long> mastered) {
        return unlockedConcepts(mastered).stream().findFirst();
    }

        /** Concepts that became available because `justMastered` was just completed. */
    public List<Long> newlyUnlocked(Long justMastered, Set<Long> masteredIncludingIt) {
        return dependents.getOrDefault(justMastered, Set.of()).stream()
                .filter(id -> !masteredIncludingIt.contains(id))
                .filter(id -> isUnlocked(id, masteredIncludingIt))
                .toList();
    }
}