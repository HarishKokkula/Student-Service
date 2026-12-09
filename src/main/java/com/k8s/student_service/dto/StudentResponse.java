package com.k8s.student_service.dto;

public record StudentResponse(Long id, String firstName, String lastName, String email, StudentAddressResponse address) {
}
