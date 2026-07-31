package com.jonnywilliams.internshiptracker.internship;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InternshipRequest(
        @NotBlank(message = "Company is required")
        @Size(max = 150, message = "Company cannot exceed 150 characters")
        String company,

        @NotBlank(message = "Position is required")
        @Size(max = 200, message = "Position cannot exceed 200 characters")
        String position,

        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        @Size(max = 500, message = "Application URL cannot exceed 500 characters")
        String applicationUrl,

        ApplicationStatus status,
        LocalDate deadline,
        LocalDate appliedDate,
        String notes
) {
}