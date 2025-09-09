package com.lernplatform.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @NotBlank @Size(max = 64, min = 2) String vorname,
        @NotBlank @Size(max = 64, min = 2) String nachname,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Size(min = 8) String confirmPassword,
        Long matrikelNummer,
        String studiengang
) {
}
