package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDTO;
import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.formation.proxibanque.entity.Virement;
import org.formation.proxibanque.entity.enums.TypeCompte;
import org.formation.proxibanque.exception.CompteDejaExistantException;
import org.formation.proxibanque.exception.CompteNonSoldeException;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.mapper.CompteMapper;
import org.formation.proxibanque.repository.CarteBancaireRepository;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.CompteRepository;
import org.formation.proxibanque.repository.VirementRepository;
import org.formation.proxibanque.service.ICompteService;
import org.formation.proxibanque.service.NumeroGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CompteServiceImpl implements ICompteService {

    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;
    private final CarteBancaireRepository carteRepository;
    private final VirementRepository virementRepository;
    private final NumeroGenerator numeroGenerator;

    @Override
    public CompteDTO ouvrirCompte(Long clientId, TypeCompte type) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RessourceIntrouvableException("Client", clientId));

        Class<? extends Compte> classe = type == TypeCompte.COURANT ? CompteCourant.class : CompteEpargne.class;
        boolean dejaOuvert = client.getComptes().stream().anyMatch(classe::isInstance);
        if (dejaOuvert) {
            throw new CompteDejaExistantException(clientId, type.name());
        }

        Compte compte = type == TypeCompte.COURANT ? new CompteCourant() : new CompteEpargne();
        compte.setNumeroCompte(numeroGenerator.numeroCompte());
        compte.setSolde(0);
        compte.setDateOuverture(LocalDate.now());
        compte.setClient(client);
        client.getComptes().add(compte);

        return CompteMapper.toDTO(compteRepository.save(compte));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteDTO> listerComptesClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new RessourceIntrouvableException("Client", clientId);
        }
        return compteRepository.findByClientId(clientId).stream()
                .map(CompteMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompteDTO getCompte(Long compteId) {
        return compteRepository.findById(compteId)
                .map(CompteMapper::toDTO)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte", compteId));
    }

    @Override
    public void fermerCompte(Long compteId) {
        Compte compte = compteRepository.findByIdForUpdate(compteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte", compteId));

        // Règle : un compte créditeur ou débiteur ne peut pas être supprimé
        if (compte.getSolde() != 0) {
            throw new CompteNonSoldeException(compte.getNumeroCompte(), compte.getSolde());
        }

        // 1. Cartes adossées au compte : désactivées et détachées
        for (CarteBancaire carte : carteRepository.findByCompteId(compteId)) {
            carte.desactiver();
            carte.setCompte(null);
        }

        // 2. Virements : on garde l'historique (numéros copiés), on lâche la référence au compte
        for (Virement v : virementRepository.findByCompteDebitIdOrCompteCreditIdOrderByDateDesc(compteId, compteId)) {
            if (compte.equals(v.getCompteDebit())) v.setCompteDebit(null);
            if (compte.equals(v.getCompteCredit())) v.setCompteCredit(null);
        }

        // 3. Suppression : orphanRemoval sur Client.comptes supprime la ligne
        Client client = compte.getClient();
        if (client != null) {
            client.getComptes().remove(compte);
        } else {
            compteRepository.delete(compte);
        }
    }
}