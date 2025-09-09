package com.lernplatform.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EinheitForm(
        @NotBlank @Size(max = 128, min = 4) String titel,
        @NotBlank @Size(max = 5000, min = 4) String einheitInhalt


){}
