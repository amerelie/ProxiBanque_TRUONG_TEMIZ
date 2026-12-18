package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Virement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double montant;

    @Column(nullable = false)
    private LocalDateTime date;

    private String libelle;

    /** Nullable : mis à null si le client du compte est supprimé (l'historique reste). */
    @ManyToOne
    @JoinColumn(name = "compte_debit_id")
    private Compte compteDebit;

    @ManyToOne
    @JoinColumn(name = "compte_credit_id")
    private Compte compteCredit;

    /** Numéros copiés pour garder un historique lisible même après suppression des comptes. */
    @Column(nullable = false, length = 11)
    private String numeroCompteDebit;

    @Column(nullable = false, length = 11)
    private String numeroCompteCredit;
}