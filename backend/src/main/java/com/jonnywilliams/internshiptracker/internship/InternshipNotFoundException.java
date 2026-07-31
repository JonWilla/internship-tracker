package com.jonnywilliams.internshiptracker.internship;

public class InternshipNotFoundException extends RuntimeException {

    public InternshipNotFoundException(Long id) {
        super("Internship not found with id: " + id);
    }
}