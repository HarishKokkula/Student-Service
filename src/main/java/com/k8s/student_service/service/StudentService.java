package com.k8s.student_service.service;

import com.k8s.student_service.client.AddressClient;
import com.k8s.student_service.dto.StudentRequest;
import com.k8s.student_service.dto.StudentResponse;
import com.k8s.student_service.dto.StudentAddressResponse;
import com.k8s.student_service.entity.Student;
import com.k8s.student_service.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.extern.slf4j.Slf4j;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Slf4j
public class StudentService {
    private final StudentRepository repository;
    private final AddressClient addressClient;

    public StudentService(StudentRepository repository, AddressClient addressClient) {
        this.repository = repository;
        this.addressClient = addressClient;
    }

    public StudentResponse get(Long id) {
        Student s = repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Student not found"));
        return response(s);
    }

    public java.util.List<StudentResponse> all() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional
    public StudentResponse save(StudentRequest r) {
        log.debug("Persisting student and address request");
        Student s=repository.saveAndFlush(new Student(r.firstName(),r.lastName(),r.email()));
        if(r.address()!=null) {
            var address = addressClient.create(s.getId(),r.address());
            s.setAddressId(address.id());
            s=repository.saveAndFlush(s);
            log.info("Created student {} with address {}", s.getId(), s.getAddressId());
        } else {
            log.info("Created student {} without an address", s.getId());
        }
        return response(s);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest r) {
        log.debug("Updating student {} and its address", id);
        Student s = repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Student not found"));
        s.setFirstName(r.firstName());
        s.setLastName(r.lastName());
        s.setEmail(r.email());
        s=repository.saveAndFlush(s);
        if(r.address()!=null) {
            var address = addressClient.update(s.getId(),r.address());
            s.setAddressId(address.id());
            s=repository.saveAndFlush(s);
            log.info("Updated student {} with address {}", s.getId(), s.getAddressId());
        }
        return response(s);
    }

    public void delete(Long id) {
        log.info("Removing student {}", id);
        if (!repository.existsById(id)) throw new ResponseStatusException(NOT_FOUND, "Student not found");
        repository.deleteById(id);
    }

    private StudentResponse response(Student s) {
        return new StudentResponse(s.getId(),s.getFirstName(),s.getLastName(),s.getEmail(),StudentAddressResponse.from(addressClient.findByStudentId(s.getId())));
    }
}
