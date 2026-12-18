package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.CompteDTO;
import org.formation.proxibanque.entity.enums.TypeCompte;

import java.util.List;

public interface ICompteService {

    CompteDTO ouvrirCompte(Long clientId, TypeCompte type);

    List<CompteDTO> listerComptesClient(Long clientId);

    CompteDTO getCompte(Long compteId);

    /** Supprime un compte soldé (solde = 0) sans supprimer le client. */
    void fermerCompte(Long compteId);
}