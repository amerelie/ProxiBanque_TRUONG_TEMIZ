package org.formation.proxibanque.dto;

import java.time.LocalDateTime;

public record VirementDTO(
        Long id,
        double montant,
        LocalDateTime date,
        String libelle,
        String numeroCompteDebit,
        String numeroCompteCredit
) {
}