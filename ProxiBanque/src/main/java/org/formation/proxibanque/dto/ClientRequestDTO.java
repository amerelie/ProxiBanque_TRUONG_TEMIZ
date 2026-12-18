package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ClientRequestDTO(
        @NotBlank String nom,
        @NotBlank String prenom,
        String adresse,
        @Pattern(regexp = "^\\d{5}$", message = "doit contenir 5 chiffres") String codePostal,
        String ville,
        @Pattern(regexp = "^0\\d{9}$", message = "doit être au format 0XXXXXXXXX") String telephone
) {
}