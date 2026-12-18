package org.formation.proxibanque.dto;

import java.time.LocalDate;
import java.util.List;

public record AgenceDTO(
        String id,
        LocalDate dateCreation,
        GerantDTO gerant,
        List<ConseillerDTO> conseillers
) {
}