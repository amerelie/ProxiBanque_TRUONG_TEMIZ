package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.VirementDTO;
import org.formation.proxibanque.dto.VirementRequestDTO;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.Virement;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.formation.proxibanque.exception.VirementInvalideException;
import org.formation.proxibanque.mapper.VirementMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.CompteRepository;
import org.formation.proxibanque.repository.VirementRepository;
import org.formation.proxibanque.service.IVirementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class VirementServiceImpl implements IVirementService {

    private final CompteRepository compteRepository;
    private final VirementRepository virementRepository;
    private final ClientRepository clientRepository;

    @Override
    public VirementDTO effectuerVirement(VirementRequestDTO dto) {
        Long idDebit = dto.compteDebitId();
        Long idCredit = dto.compteCreditId();
        double montant = dto.montant();

        // 1. Contrôles de base
        if (idDebit.equals(idCredit)) {
            throw new VirementInvalideException("Le compte débité et le compte crédité doivent être différents");
        }

        // 2. Verrouillage des 2 comptes, toujours dans le même ordre (id croissant) pour éviter les deadlocks
        Compte premier = verrouiller(Math.min(idDebit, idCredit));
        Compte second = verrouiller(Math.max(idDebit, idCredit));
        Compte debit = premier.getId().equals(idDebit) ? premier : second;
        Compte credit = debit == premier ? second : premier;

        // 3. Règle métier : solde (+ découvert pour un compte courant) suffisant
        if (!debit.peutDebiter(montant)) {
            throw new SoldeInsuffisantException(debit.getNumeroCompte(), montant, debit.getDisponible());
        }

        // 4. Opération (atomique grâce à @Transactional : tout ou rien)
        debit.debiter(montant);
        credit.crediter(montant);

        // 5. Trace pour l'historique
        Virement v = new Virement();
        v.setMontant(montant);
        v.setDate(LocalDateTime.now());
        v.setLibelle(dto.libelle());
        v.setCompteDebit(debit);
        v.setCompteCredit(credit);
        v.setNumeroCompteDebit(debit.getNumeroCompte());
        v.setNumeroCompteCredit(credit.getNumeroCompte());

        return VirementMapper.toDTO(virementRepository.save(v));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VirementDTO> historiqueCompte(Long compteId) {
        if (!compteRepository.existsById(compteId)) {
            throw new RessourceIntrouvableException("Compte", compteId);
        }
        return virementRepository.findByCompteDebitIdOrCompteCreditIdOrderByDateDesc(compteId, compteId)
                .stream().map(VirementMapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VirementDTO> historiqueClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new RessourceIntrouvableException("Client", clientId);
        }
        return virementRepository.findByClientId(clientId)
                .stream().map(VirementMapper::toDTO).toList();
    }

    private Compte verrouiller(Long id) {
        return compteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte", id));
    }
}