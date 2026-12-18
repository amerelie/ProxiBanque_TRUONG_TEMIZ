package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;

public record EmployeRequestDTO(
        @NotBlank String nom,
        @NotBlank String prenom
) {
}