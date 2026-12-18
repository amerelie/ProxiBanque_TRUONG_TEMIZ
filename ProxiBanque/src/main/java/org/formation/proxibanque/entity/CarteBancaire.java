package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.formation.proxibanque.entity.enums.TypeCarte;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class CarteBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeCarte type;

    private LocalDate dateExpiration;

    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "compte_id")
    private CompteCourant compte;

    public void desactiver() {
        this.active = false;
    }
}