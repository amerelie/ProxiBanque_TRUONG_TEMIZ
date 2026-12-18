package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.CarteDTO;
import org.formation.proxibanque.dto.CompteDTO;
import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;

public final class CompteMapper {

    private CompteMapper() {
    }

    public static CompteDTO toDTO(Compte c) {
        Double decouvert = c instanceof CompteCourant cc ? cc.getDecouvertAutorise() : null;
        Double taux = c instanceof CompteEpargne ce ? ce.getTauxRemuneration() : null;
        return new CompteDTO(
                c.getId(),
                c.getNumeroCompte(),
                c instanceof CompteCourant ? "COURANT" : "EPARGNE",
                c.getSolde(),
                c.getDateOuverture(),
                decouvert,
                taux,
                c.getClient() != null ? c.getClient().getId() : null
        );
    }

    public static CarteDTO toDTO(CarteBancaire c) {
        return new CarteDTO(
                c.getId(),
                c.getNumero(),
                c.getType().name(),
                c.getDateExpiration(),
                c.isActive(),
                c.getClient() != null ? c.getClient().getId() : null,
                c.getCompte() != null ? c.getCompte().getId() : null
        );
    }
}