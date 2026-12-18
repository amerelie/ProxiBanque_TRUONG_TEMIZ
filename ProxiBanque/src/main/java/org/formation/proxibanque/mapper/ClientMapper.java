package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.ClientDTO;
import org.formation.proxibanque.dto.ClientRequestDTO;
import org.formation.proxibanque.entity.Client;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static ClientDTO toDTO(Client c) {
        return new ClientDTO(
                c.getId(),
                c.getNom(),
                c.getPrenom(),
                c.getAdresse(),
                c.getCodePostal(),
                c.getVille(),
                c.getTelephone(),
                c.getConseiller() != null ? c.getConseiller().getId() : null,
                c.getComptes().stream().map(CompteMapper::toDTO).toList()
        );
    }

    public static void remplir(Client c, ClientRequestDTO dto) {
        c.setNom(dto.nom());
        c.setPrenom(dto.prenom());
        c.setAdresse(dto.adresse());
        c.setCodePostal(dto.codePostal());
        c.setVille(dto.ville());
        c.setTelephone(dto.telephone());
    }
}