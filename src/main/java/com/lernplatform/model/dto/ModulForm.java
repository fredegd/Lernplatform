package com.lernplatform.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModulForm(
        @NotBlank @Size(max = 128, min = 4) String titel,
        @NotBlank @Size(max = 512, min = 4) String beschreibung
) {
}
