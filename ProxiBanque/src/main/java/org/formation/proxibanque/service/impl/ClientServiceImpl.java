package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientDTO;
import org.formation.proxibanque.dto.ClientRequestDTO;
import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.entity.Virement;
import org.formation.proxibanque.exception.CompteNonSoldeException;
import org.formation.proxibanque.exception.LimiteClientException;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.mapper.ClientMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.formation.proxibanque.repository.VirementRepository;
import org.formation.proxibanque.service.IClientService;
import org.formation.proxibanque.service.NumeroGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final ClientRepository clientRepository;
    private final ConseillerRepository conseillerRepository;
    private final VirementRepository virementRepository;
    private final NumeroGenerator numeroGenerator;

    @Override
    public ClientDTO creerClient(Long conseillerId, ClientRequestDTO dto) {
        Conseiller conseiller = trouverConseiller(conseillerId);

        if (clientRepository.countByConseillerId(conseillerId) >= Conseiller.MAX_CLIENTS) {
            throw new LimiteClientException(conseillerId, Conseiller.MAX_CLIENTS);
        }

        Client client = new Client();
        ClientMapper.remplir(client, dto);
        client.setConseiller(conseiller);
        conseiller.getClients().add(client);

        CompteCourant compte = new CompteCourant();
        compte.setNumeroCompte(numeroGenerator.numeroCompte());
        compte.setSolde(0);
        compte.setDateOuverture(LocalDate.now());
        compte.setClient(client);
        client.getComptes().add(compte);

        return ClientMapper.toDTO(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO getClient(Long clientId) {
        return ClientMapper.toDTO(trouverClient(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> listerClientsConseiller(Long conseillerId) {
        trouverConseiller(conseillerId);
        return clientRepository.findByConseillerId(conseillerId).stream()
                .map(ClientMapper::toDTO)
                .toList();
    }

    @Override
    public ClientDTO modifierClient(Long clientId, ClientRequestDTO dto) {
        Client client = trouverClient(clientId);
        ClientMapper.remplir(client, dto);
        return ClientMapper.toDTO(client);
    }

    @Override
    public void supprimerClient(Long clientId) {
        Client client = trouverClient(clientId);

        // 0. Règle : aucun compte créditeur ou débiteur
        for (Compte compte : client.getComptes()) {
            if (compte.getSolde() != 0) {
                throw new CompteNonSoldeException(compte.getNumeroCompte(), compte.getSolde());
            }
        }

        // 1. Désactivation des cartes (gardées en base, détachées)
        for (CarteBancaire carte : client.getCartes()) {
            carte.desactiver();
            carte.setCompte(null);
            carte.setClient(null);
        }
        client.getCartes().clear();

        // 2. Virements : historique conservé, références aux comptes supprimés retirées
        for (Virement v : virementRepository.findByClientId(clientId)) {
            if (v.getCompteDebit() != null && client.getComptes().contains(v.getCompteDebit())) {
                v.setCompteDebit(null);
            }
            if (v.getCompteCredit() != null && client.getComptes().contains(v.getCompteCredit())) {
                v.setCompteCredit(null);
            }
        }

        // 3. Détachement du conseiller
        if (client.getConseiller() != null) {
            client.getConseiller().getClients().remove(client);
        }

        // 4. Suppression du client -> comptes supprimés (cascade + orphanRemoval)
        clientRepository.delete(client);
    }

    private Client trouverClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Client", id));
    }

    private Conseiller trouverConseiller(Long id) {
        return conseillerRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Conseiller", id));
    }
}