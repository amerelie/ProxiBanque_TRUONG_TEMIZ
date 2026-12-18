package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.AgenceDTO;
import org.formation.proxibanque.dto.ConseillerDTO;
import org.formation.proxibanque.dto.GerantDTO;
import org.formation.proxibanque.entity.Agence;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.entity.Gerant;

public final class OrganisationMapper {

    private OrganisationMapper() {
    }

    public static GerantDTO toDTO(Gerant g) {
        if (g == null) return null;
        return new GerantDTO(
                g.getId(),
                g.getNom(),
                g.getPrenom(),
                g.getAgence() != null ? g.getAgence().getId() : null
        );
    }

    public static ConseillerDTO toDTO(Conseiller c) {
        return new ConseillerDTO(
                c.getId(),
                c.getNom(),
                c.getPrenom(),
                c.getAgence() != null ? c.getAgence().getId() : null,
                c.getClients().size()
        );
    }

    public static AgenceDTO toDTO(Agence a) {
        return new AgenceDTO(
                a.getId(),
                a.getDateCreation(),
                toDTO(a.getGerant()),
                a.getConseillers().stream().map(OrganisationMapper::toDTO).toList()
        );
    }
}