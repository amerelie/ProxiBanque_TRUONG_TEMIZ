package org.formation.proxibanque.dto;

import java.util.List;

public record ClientDTO(
        Long id,
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone,
        Long conseillerId,
        List<CompteDTO> comptes
) {
}