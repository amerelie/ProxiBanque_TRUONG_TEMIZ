package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Conseiller extends Employe {

    public static final int MAX_CLIENTS = 10;

    @ManyToOne
    @JoinColumn(name = "agence_id")
    private Agence agence;

    @OneToMany(mappedBy = "conseiller")
    private List<Client> clients = new ArrayList<>();
}