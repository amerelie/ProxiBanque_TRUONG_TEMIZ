package org.formation.proxibanque.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("EPARGNE")
@Getter
@Setter
public class CompteEpargne extends Compte {

    public static final double TAUX_PAR_DEFAUT = 0.03;

    private double tauxRemuneration = TAUX_PAR_DEFAUT;

    /** Pas de découvert sur un compte épargne. */
    @Override
    public double getDisponible() {
        return getSolde();
    }
}