package com.jonnywilliams.internshiptracker.internship;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternshipServiceTest {

    @Mock
    private InternshipRepository repository;

    private InternshipService service;

    @BeforeEach
    void setUp() {
        service = new InternshipService(repository);
    }

    @Test
    void findAllReturnsInternshipsFromRepository() {
        Internship internship = createInternship(
                "Google",
                "Software Engineering Intern"
        );

        when(repository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(internship));

        List<Internship> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Google", result.getFirst().getCompany());
        assertEquals(
                "Software Engineering Intern",
                result.getFirst().getPosition()
        );

        verify(repository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void findByIdReturnsExistingInternship() {
        Internship internship = createInternship(
                "Google",
                "Software Engineering Intern"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(internship));

        Internship result = service.findById(1L);

        assertSame(internship, result);
        assertEquals("Google", result.getCompany());

        verify(repository).findById(1L);
    }

    @Test
    void findByIdThrowsExceptionWhenInternshipDoesNotExist() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        InternshipNotFoundException exception =
                assertThrows(
                        InternshipNotFoundException.class,
                        () -> service.findById(99L)
                );

        assertEquals(
                "Internship not found with id: 99",
                exception.getMessage()
        );

        verify(repository).findById(99L);
    }

    @Test
    void createCopiesRequestAndUsesSavedAsDefaultStatus() {
        InternshipRequest request = new InternshipRequest(
                "Northrop Grumman",
                "Software Engineering Intern",
                "Baltimore, MD",
                "https://example.com/internship",
                null,
                null,
                null,
                "Preparing application"
        );

        when(repository.save(any(Internship.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Internship result = service.create(request);

        assertEquals("Northrop Grumman", result.getCompany());
        assertEquals(
                "Software Engineering Intern",
                result.getPosition()
        );
        assertEquals("Baltimore, MD", result.getLocation());
        assertEquals(ApplicationStatus.SAVED, result.getStatus());
        assertEquals("Preparing application", result.getNotes());

        verify(repository).save(any(Internship.class));
    }

    @Test
    void updateChangesExistingInternship() {
        Internship existing = createInternship(
                "Anduril",
                "Software Engineer Intern"
        );

        InternshipRequest request = new InternshipRequest(
                "Anduril Industries",
                "Software Engineer Intern 2027",
                "Costa Mesa, CA",
                "https://example.com/anduril",
                ApplicationStatus.APPLIED,
                null,
                null,
                "Application submitted"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        Internship result = service.update(1L, request);

        assertEquals("Anduril Industries", result.getCompany());
        assertEquals(
                "Software Engineer Intern 2027",
                result.getPosition()
        );
        assertEquals(ApplicationStatus.APPLIED, result.getStatus());
        assertEquals("Application submitted", result.getNotes());

        verify(repository).findById(1L);
        verify(repository).save(existing);
    }

    @Test
    void deleteRemovesExistingInternship() {
        Internship internship = createInternship(
                "Google",
                "Software Engineering Intern"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(internship));

        service.delete(1L);

        verify(repository).findById(1L);
        verify(repository).delete(internship);
    }

    private Internship createInternship(
            String company,
            String position
    ) {
        Internship internship = new Internship();
        internship.setCompany(company);
        internship.setPosition(position);
        internship.setStatus(ApplicationStatus.SAVED);
        return internship;
    }
}