package com.k8s.student_service.controller;

import com.k8s.student_service.dto.StudentRequest;
import com.k8s.student_service.dto.StudentResponse;
import com.k8s.student_service.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/students")
@Slf4j
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest r) {
        log.info("Creating student with email {}", r.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(r));
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) {
        log.info("Fetching student with id {}", id);
        return service.get(id);
    }

    @GetMapping
    public java.util.List<StudentResponse> all() {
        log.info("Fetching all students");
        return service.all();
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest r) {
        log.info("Updating student with id {}", id);
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("Deleting student with id {}", id);
        service.delete(id);
    }
}
