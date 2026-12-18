package org.formation.proxibanque.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VirementRequestDTO(
        @NotNull Long compteDebitId,
        @NotNull Long compteCreditId,
        @NotNull @Positive @Digits(integer = 12, fraction = 2, message = "2 décimales maximum") Double montant,
        @Size(max = 140) String libelle
) {
}