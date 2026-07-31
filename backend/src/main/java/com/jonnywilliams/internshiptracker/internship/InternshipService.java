package com.jonnywilliams.internshiptracker.internship;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InternshipService {

    private final InternshipRepository repository;

    public InternshipService(InternshipRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Internship> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Internship findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new InternshipNotFoundException(id));
    }

    public Internship create(InternshipRequest request) {
        Internship internship = new Internship();
        copyRequest(request, internship);
        return repository.save(internship);
    }

    public Internship update(Long id, InternshipRequest request) {
        Internship internship = findById(id);
        copyRequest(request, internship);
        return repository.save(internship);
    }

    public void delete(Long id) {
        Internship internship = findById(id);
        repository.delete(internship);
    }

    private void copyRequest(
            InternshipRequest request,
            Internship internship
    ) {
        internship.setCompany(request.company());
        internship.setPosition(request.position());
        internship.setLocation(request.location());
        internship.setApplicationUrl(request.applicationUrl());

        internship.setStatus(
                request.status() == null
                        ? ApplicationStatus.SAVED
                        : request.status()
        );

        internship.setDeadline(request.deadline());
        internship.setAppliedDate(request.appliedDate());
        internship.setNotes(request.notes());
    }
}