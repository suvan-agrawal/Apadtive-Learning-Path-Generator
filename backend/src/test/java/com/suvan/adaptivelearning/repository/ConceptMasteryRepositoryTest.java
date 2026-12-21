package com.suvan.adaptivelearning.repository;

import com.suvan.adaptivelearning.TestcontainersConfiguration;
import com.suvan.adaptivelearning.entity.*;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ConceptMasteryRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired ConceptMasteryRepository masteryRepo;
    @Autowired EntityManagerFactory emf;

    private AppUser user; 

    @BeforeEach
    void setUp() {
        Domain dsa = em.persist(new Domain("Test Domain", "test-domain"));
        user = em.persist(new AppUser("Test", "test@example.com", "hash"));

        for (int i = 1; i <= 15; i++) {
            Concept concept = em.persist(new Concept(dsa, "Concept " + i, "desc", 1));
            em.persist(new ConceptMastery(user, concept));
        }
        em.flush();   // send the INSERTs to the database now
        em.clear();   // forget everything Hibernate has in memory
    }

    private Statistics stats() {
        return emf.unwrap(SessionFactory.class).getStatistics();
    }

    @Test
    void naiveQueryCausesNPlusOne() {
        stats().clear();

        List<ConceptMastery> list = masteryRepo.findByUserId(user.getId());
        list.forEach(m -> m.getConcept().getName());

        assertThat(stats().getPrepareStatementCount()).isEqualTo(16);  // 1 + 15
    }

    @Test
    void joinFetchLoadsEverythingInOneQuery() {
        stats().clear();

        List<ConceptMastery> list = masteryRepo.findByUserIdWithConcept(user.getId());
        list.forEach(m -> m.getConcept().getName());

        assertThat(stats().getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void databaseRejectsDuplicateMasteryRow() {
        ConceptMastery existing = masteryRepo.findByUserId(user.getId()).get(0);

        assertThatThrownBy(() ->
                masteryRepo.saveAndFlush(new ConceptMastery(existing.getUser(), existing.getConcept())))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}