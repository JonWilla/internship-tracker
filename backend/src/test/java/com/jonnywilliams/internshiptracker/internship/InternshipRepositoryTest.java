package com.jonnywilliams.internshiptracker.internship;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
class InternshipRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private InternshipRepository repository;

    @Test
    void savePersistsInternshipInPostgreSql() {
        Internship internship = new Internship();
        internship.setCompany("NASA");
        internship.setPosition("Student Trainee");
        internship.setStatus(ApplicationStatus.SAVED);

        Internship saved = repository.saveAndFlush(internship);

        assertNotNull(saved.getId());

        Optional<Internship> found =
                repository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("NASA", found.get().getCompany());
        assertEquals(
                "Student Trainee",
                found.get().getPosition()
        );
        assertEquals(
                ApplicationStatus.SAVED,
                found.get().getStatus()
        );
    }

    @Test
    void deleteRemovesInternshipFromPostgreSql() {
        Internship internship = new Internship();
        internship.setCompany("Anduril Industries");
        internship.setPosition("Software Engineer Intern");
        internship.setStatus(ApplicationStatus.APPLIED);

        Internship saved = repository.saveAndFlush(internship);
        Long id = saved.getId();

        repository.delete(saved);
        repository.flush();

        assertFalse(repository.findById(id).isPresent());
    }
}