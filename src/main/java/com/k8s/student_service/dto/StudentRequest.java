package com.k8s.student_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(@NotBlank String firstName, @NotBlank String lastName, @NotBlank @Email String email, @Valid StudentAddressRequest address) {
}
