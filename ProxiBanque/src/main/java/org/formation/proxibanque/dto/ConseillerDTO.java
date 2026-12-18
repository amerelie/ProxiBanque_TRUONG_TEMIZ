package org.formation.proxibanque.dto;

public record ConseillerDTO(
        Long id,
        String nom,
        String prenom,
        String agenceId,
        int nbClients
) {
}