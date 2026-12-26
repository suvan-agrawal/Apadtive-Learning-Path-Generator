package com.suvan.adaptivelearning.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGraphTest {

    // 1 -> 2 -> 3 -> 4 -> 6
    //  \__/ \__/ \-> 5 -/       (3 needs 1 and 2; 6 needs both 4 and 5)
    private static final Map<Long, Set<Long>> EDGES = Map.of(
            1L, Set.of(),
            2L, Set.of(1L),
            3L, Set.of(1L, 2L),
            4L, Set.of(3L),
            5L, Set.of(3L),
            6L, Set.of(4L, 5L));

    private final KnowledgeGraph graph = new KnowledgeGraph(EDGES);

    @Test
    void everyConceptComesAfterItsPrerequisites() {
        List<Long> order = graph.topologicalOrder();

        assertThat(order).hasSize(6);
        EDGES.forEach((concept, prereqs) ->
                prereqs.forEach(prereq ->
                        assertThat(order.indexOf(prereq)).isLessThan(order.indexOf(concept))));
    }

    @Test
    void cycleIsDetected() {
        KnowledgeGraph cyclic = new KnowledgeGraph(Map.of(
                1L, Set.of(2L),
                2L, Set.of(1L)));

        assertThatThrownBy(cyclic::topologicalOrder)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cycle");
    }

    @Test
    void onlyRootConceptIsUnlockedForNewStudent() {
        assertThat(graph.unlockedConcepts(Set.of())).containsExactly(1L);
        assertThat(graph.nextConcept(Set.of())).contains(1L);
    }

    @Test
    void conceptStaysLockedUntilAllPrerequisitesAreMastered() {
        // 3 needs BOTH 1 and 2
        assertThat(graph.isUnlocked(3L, Set.of(1L))).isFalse();
        assertThat(graph.isUnlocked(3L, Set.of(1L, 2L))).isTrue();
    }

    @Test
    void masteringOneConceptCanUnlockSeveral() {
        assertThat(graph.unlockedConcepts(Set.of(1L, 2L, 3L))).containsExactly(4L, 5L);
    }

    @Test
    void diamondJoinWaitsForBothBranches() {
        assertThat(graph.isUnlocked(6L, Set.of(1L, 2L, 3L, 4L))).isFalse();
        assertThat(graph.isUnlocked(6L, Set.of(1L, 2L, 3L, 4L, 5L))).isTrue();
    }

    @Test
    void nothingLeftToLearnWhenEverythingIsMastered() {
        Set<Long> all = Set.of(1L, 2L, 3L, 4L, 5L, 6L);
        assertThat(graph.nextConcept(all)).isEqualTo(Optional.empty());
    }

        @Test
    void masteringThreeUnlocksFourAndFive() {
        assertThat(graph.newlyUnlocked(3L, Set.of(1L, 2L, 3L))).containsExactly(4L, 5L);
    }

    @Test
    void masteringOneBranchOfDiamondUnlocksNothing() {
        assertThat(graph.newlyUnlocked(4L, Set.of(1L, 2L, 3L, 4L))).isEmpty();
    }

    @Test
    void masteringSecondBranchUnlocksTheJoin() {
        assertThat(graph.newlyUnlocked(5L, Set.of(1L, 2L, 3L, 4L, 5L))).containsExactly(6L);
    }
}