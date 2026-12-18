package org.formation.proxibanque.dto;

import java.time.LocalDate;

public record CompteDTO(
        Long id,
        String numeroCompte,
        String type,
        double solde,
        LocalDate dateOuverture,
        Double decouvertAutorise,
        Double tauxRemuneration,
        Long clientId
) {
}