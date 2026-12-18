package org.formation.proxibanque.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("COURANT")
@Getter
@Setter
public class CompteCourant extends Compte {

    public static final double DECOUVERT_PAR_DEFAUT = 1000;

    private double decouvertAutorise = DECOUVERT_PAR_DEFAUT;

    /** Solde + découvert autorisé. */
    @Override
    public double getDisponible() {
        return getSolde() + decouvertAutorise;
    }
}