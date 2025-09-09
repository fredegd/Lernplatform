package com.lernplatform.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record KursForm(
        @NotBlank @Size(max = 128, min = 4) String titel,
        @NotBlank @Size(max = 512, min = 4) String beschreibung,
        @NotBlank @Size(max = 64, min = 4) String studiengang,
        @NotNull Long modulId) {
}
