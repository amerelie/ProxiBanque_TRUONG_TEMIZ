package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_compte")
@Getter
@Setter
public abstract class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 11)
    private String numeroCompte;

    private double solde;

    @Column(nullable = false)
    private LocalDate dateOuverture;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    /** Montant maximum qu'on peut retirer du compte. */
    public abstract double getDisponible();

    public boolean peutDebiter(double montant) {
        return montant <= getDisponible();
    }

    public void debiter(double montant) {
        this.solde = arrondir(this.solde - montant);
    }

    public void crediter(double montant) {
        this.solde = arrondir(this.solde + montant);
    }

    private static double arrondir(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}