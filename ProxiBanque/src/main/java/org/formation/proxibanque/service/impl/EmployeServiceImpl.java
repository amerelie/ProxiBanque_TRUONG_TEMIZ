package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ConseillerDTO;
import org.formation.proxibanque.dto.EmployeRequestDTO;
import org.formation.proxibanque.dto.GerantDTO;
import org.formation.proxibanque.entity.Agence;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.entity.Gerant;
import org.formation.proxibanque.exception.ConseillerAvecClientsException;
import org.formation.proxibanque.exception.LimiteClientException;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.mapper.OrganisationMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.formation.proxibanque.repository.GerantRepository;
import org.formation.proxibanque.service.IEmployeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final GerantRepository gerantRepository;
    private final ConseillerRepository conseillerRepository;
    private final ClientRepository clientRepository;

    // ---------- Gérants ----------

    @Override
    public GerantDTO creerGerant(EmployeRequestDTO dto) {
        Gerant g = new Gerant();
        g.setNom(dto.nom());
        g.setPrenom(dto.prenom());
        return OrganisationMapper.toDTO(gerantRepository.save(g));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GerantDTO> listerGerants() {
        return gerantRepository.findAll().stream().map(OrganisationMapper::toDTO).toList();
    }

    @Override
    public void supprimerGerant(Long gerantId) {
        Gerant gerant = gerantRepository.findById(gerantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Gérant", gerantId));

        // L'agence perd son gérant (la FK gerant_id est côté Agence)
        Agence agence = gerant.getAgence();
        if (agence != null) {
            agence.setGerant(null);
            gerant.setAgence(null);
        }
        gerantRepository.delete(gerant);
    }

    // ---------- Conseillers ----------

    @Override
    public ConseillerDTO creerConseiller(EmployeRequestDTO dto) {
        Conseiller c = new Conseiller();
        c.setNom(dto.nom());
        c.setPrenom(dto.prenom());
        return OrganisationMapper.toDTO(conseillerRepository.save(c));
    }

    @Override
    @Transactional(readOnly = true)
    public ConseillerDTO getConseiller(Long conseillerId) {
        return OrganisationMapper.toDTO(trouverConseiller(conseillerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConseillerDTO> listerConseillers() {
        return conseillerRepository.findAll().stream().map(OrganisationMapper::toDTO).toList();
    }

    @Override
    public void supprimerConseiller(Long conseillerId) {
        Conseiller conseiller = trouverConseiller(conseillerId);

        // Règle : on ne supprime pas un conseiller qui a encore des clients
        long nbClients = clientRepository.countByConseillerId(conseillerId);
        if (nbClients > 0) {
            throw new ConseillerAvecClientsException(conseillerId, nbClients);
        }

        Agence agence = conseiller.getAgence();
        if (agence != null) {
            agence.getConseillers().remove(conseiller);
            conseiller.setAgence(null);
        }
        conseillerRepository.delete(conseiller);
    }

    @Override
    public ConseillerDTO affecterClient(Long conseillerId, Long clientId) {
        Conseiller conseiller = trouverConseiller(conseillerId);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RessourceIntrouvableException("Client", clientId));

        if (client.getConseiller() != null && client.getConseiller().getId().equals(conseillerId)) {
            return OrganisationMapper.toDTO(conseiller);
        }

        if (clientRepository.countByConseillerId(conseillerId) >= Conseiller.MAX_CLIENTS) {
            throw new LimiteClientException(conseillerId, Conseiller.MAX_CLIENTS);
        }

        Conseiller ancien = client.getConseiller();
        if (ancien != null) {
            ancien.getClients().remove(client);
        }

        client.setConseiller(conseiller);
        conseiller.getClients().add(client);
        return OrganisationMapper.toDTO(conseiller);
    }

    private Conseiller trouverConseiller(Long id) {
        return conseillerRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Conseiller", id));
    }
}