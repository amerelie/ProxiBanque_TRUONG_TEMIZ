package org.formation.proxibanque.dto;

import java.time.LocalDate;

public record CarteDTO(
        Long id,
        String numero,
        String type,
        LocalDate dateExpiration,
        boolean active,
        Long clientId,
        Long compteId
) {
}