package com.k8s.student_service.dto;

public record StudentAddressResponse(String city, String state, String country, String pincode) {
    public static StudentAddressResponse from(AddressResponse a) {
        return a == null ? null : new StudentAddressResponse(a.city(), a.state(), a.country(), a.pincode());
    }
}
