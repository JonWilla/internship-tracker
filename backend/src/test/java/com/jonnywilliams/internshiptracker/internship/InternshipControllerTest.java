package com.jonnywilliams.internshiptracker.internship;

import com.jonnywilliams.internshiptracker.config.SecurityConfig;
import com.jonnywilliams.internshiptracker.exception.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InternshipController.class)
@Import({
        SecurityConfig.class,
        ApiExceptionHandler.class
})
class InternshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InternshipService service;

    @Test
    void findAllReturnsInternships() throws Exception {
        Internship internship = createInternship(
                "Google",
                "Software Engineering Intern",
                ApplicationStatus.APPLIED
        );

        when(service.findAll()).thenReturn(List.of(internship));

        mockMvc.perform(get("/api/internships"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$[0].company").value("Google"))
                .andExpect(jsonPath("$[0].position")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$[0].status").value("APPLIED"));

        verify(service).findAll();
    }

    @Test
    void findByIdReturnsInternship() throws Exception {
        Internship internship = createInternship(
                "NASA",
                "Student Trainee",
                ApplicationStatus.SAVED
        );

        when(service.findById(1L)).thenReturn(internship);

        mockMvc.perform(get("/api/internships/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("NASA"))
                .andExpect(jsonPath("$.position").value("Student Trainee"))
                .andExpect(jsonPath("$.status").value("SAVED"));

        verify(service).findById(1L);
    }

    @Test
    void createReturns201AndCreatedInternship() throws Exception {
        Internship created = createInternship(
                "Northrop Grumman",
                "Software Engineering Intern",
                ApplicationStatus.SAVED
        );

        when(service.create(any(InternshipRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/internships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "company": "Northrop Grumman",
                                  "position": "Software Engineering Intern",
                                  "location": "Baltimore, MD",
                                  "status": "SAVED",
                                  "notes": "Preparing application"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company")
                        .value("Northrop Grumman"))
                .andExpect(jsonPath("$.position")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$.status").value("SAVED"));

        verify(service).create(any(InternshipRequest.class));
    }

    @Test
    void updateReturnsUpdatedInternship() throws Exception {
        Internship updated = createInternship(
                "Anduril Industries",
                "Software Engineer Intern 2027",
                ApplicationStatus.APPLIED
        );
        updated.setNotes("Application submitted");

        when(service.update(eq(1L), any(InternshipRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/internships/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "company": "Anduril Industries",
                                  "position": "Software Engineer Intern 2027",
                                  "location": "Costa Mesa, CA",
                                  "status": "APPLIED",
                                  "notes": "Application submitted"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company")
                        .value("Anduril Industries"))
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andExpect(jsonPath("$.notes")
                        .value("Application submitted"));

        verify(service).update(eq(1L), any(InternshipRequest.class));
    }

    @Test
    void deleteReturns204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/internships/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).delete(1L);
    }

    @Test
    void createRejectsBlankCompany() throws Exception {
        mockMvc.perform(post("/api/internships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "company": "",
                                  "position": "Software Engineering Intern",
                                  "status": "SAVED"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.fields.company")
                        .value("Company is required"));

        verifyNoInteractions(service);
    }

    @Test
    void findByIdReturns404WhenInternshipDoesNotExist()
            throws Exception {

        when(service.findById(99L))
                .thenThrow(new InternshipNotFoundException(99L));

        mockMvc.perform(get("/api/internships/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Internship not found with id: 99"));

        verify(service).findById(99L);
    }

    private Internship createInternship(
            String company,
            String position,
            ApplicationStatus status
    ) {
        Internship internship = new Internship();
        internship.setCompany(company);
        internship.setPosition(position);
        internship.setStatus(status);
        return internship;
    }
}