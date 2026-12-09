package com.k8s.student_service.dto;

import jakarta.validation.constraints.NotBlank;

public record StudentAddressRequest(@NotBlank String city, @NotBlank String state, @NotBlank String country,
                                    @NotBlank String pincode) {
}
