package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Gerant extends Employe {

    @OneToOne(mappedBy = "gerant")
    private Agence agence;
}