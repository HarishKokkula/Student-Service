package com.k8s.student_service.dto;

public record AddressResponse(Long id, Long studentId, String city, String state, String country, String pincode) {
}
