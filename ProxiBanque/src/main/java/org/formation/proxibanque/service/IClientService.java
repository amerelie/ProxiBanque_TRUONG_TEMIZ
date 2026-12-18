package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ClientDTO;
import org.formation.proxibanque.dto.ClientRequestDTO;

import java.util.List;

public interface IClientService {

    /** Crée le client, l'affecte au conseiller et lui ouvre un compte courant. */
    ClientDTO creerClient(Long conseillerId, ClientRequestDTO dto);

    ClientDTO getClient(Long clientId);

    List<ClientDTO> listerClientsConseiller(Long conseillerId);

    ClientDTO modifierClient(Long clientId, ClientRequestDTO dto);

    /** Désactive les cartes, supprime les comptes puis le client. */
    void supprimerClient(Long clientId);
}