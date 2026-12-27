package com.suvan.adaptivelearning.service;

import com.suvan.adaptivelearning.TestcontainersConfiguration;
import com.suvan.adaptivelearning.dto.ConceptStatus;
import com.suvan.adaptivelearning.dto.PathNode;
import com.suvan.adaptivelearning.entity.AppUser;
import com.suvan.adaptivelearning.entity.Concept;
import com.suvan.adaptivelearning.entity.ConceptMastery;
import com.suvan.adaptivelearning.exception.ResourceNotFoundException;
import com.suvan.adaptivelearning.repository.AppUserRepository;
import com.suvan.adaptivelearning.repository.ConceptMasteryRepository;
import com.suvan.adaptivelearning.repository.ConceptRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Transactional
class LearningPathServiceTest {

    @Autowired LearningPathService service;
    @Autowired AppUserRepository userRepo;
    @Autowired ConceptRepository conceptRepo;
    @Autowired ConceptMasteryRepository masteryRepo;
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;

    private AppUser student;

    @BeforeEach
    void setUp() {
        student = userRepo.save(new AppUser("Test", "student@example.com", "hash"));
    }

    private void master(String conceptName) {
        Concept concept = conceptRepo.findByDomainSlug("dsa").stream()
                .filter(c -> c.getName().equals(conceptName))
                .findFirst().orElseThrow();
        ConceptMastery mastery = new ConceptMastery(student, concept);
        mastery.recordAnswer(0.96, true);
        masteryRepo.save(mastery);
    }

    private List<PathNode> path() {
        em.flush();
        em.clear();      // start from a clean session, like a real request
        return service.getPath("dsa", student.getId());
    }

    private List<String> namesWithStatus(List<PathNode> path, ConceptStatus status) {
        return path.stream().filter(n -> n.status() == status).map(PathNode::name).toList();
    }

    @Test
    void newStudentCanOnlyStartAtTheRoot() {
        List<PathNode> path = path();

        assertThat(path).hasSize(15);
        assertThat(namesWithStatus(path, ConceptStatus.AVAILABLE))
                .containsExactly("Variables & Data Types");
        assertThat(namesWithStatus(path, ConceptStatus.LOCKED)).hasSize(14);
    }

    @Test
    void masteringFoundationsUnlocksTheNextConcepts() {
        master("Variables & Data Types");
        master("Control Flow");

        List<PathNode> path = path();

        assertThat(namesWithStatus(path, ConceptStatus.MASTERED))
                .containsExactlyInAnyOrder("Variables & Data Types", "Control Flow");
        assertThat(namesWithStatus(path, ConceptStatus.AVAILABLE))
                .containsExactlyInAnyOrder("Functions & Recursion", "Arrays");
    }

    @Test
    void pathIsInValidLearningOrder() {
        List<PathNode> path = path();
        List<Long> ids = path.stream().map(PathNode::conceptId).toList();

        for (PathNode node : path) {
            for (Long prerequisiteId : node.prerequisiteIds()) {
                assertThat(ids.indexOf(prerequisiteId)).isLessThan(ids.indexOf(node.conceptId()));
            }
        }
    }

    @Test
    void nextConceptForNewStudentIsTheRoot() {
        em.flush();
        em.clear();

        assertThat(service.getNextConcept("dsa", student.getId()))
                .get().extracting(PathNode::name).isEqualTo("Variables & Data Types");
    }

    @Test
    void unknownDomainIsRejected() {
        assertThatThrownBy(() -> service.getPath("nope", student.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void loadingThePathUsesTwoQueries() {
        em.flush();
        em.clear();
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        service.getPath("dsa", student.getId());

        assertThat(stats.getPrepareStatementCount()).isEqualTo(2);
    }
}