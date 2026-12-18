package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Agence {

    @Id
    @Column(length = 5)
    private String id;

    @Column(nullable = false)
    private LocalDate dateCreation;

    @OneToOne
    @JoinColumn(name = "gerant_id", unique = true)
    private Gerant gerant;

    @OneToMany(mappedBy = "agence")
    private List<Conseiller> conseillers = new ArrayList<>();
}