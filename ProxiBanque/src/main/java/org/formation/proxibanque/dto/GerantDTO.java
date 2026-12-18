package org.formation.proxibanque.dto;

public record GerantDTO(
        Long id,
        String nom,
        String prenom,
        String agenceId
) {
}