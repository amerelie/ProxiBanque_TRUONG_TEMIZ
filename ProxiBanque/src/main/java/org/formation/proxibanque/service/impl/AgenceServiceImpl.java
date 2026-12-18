package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.AgenceDTO;
import org.formation.proxibanque.entity.Agence;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.entity.Gerant;
import org.formation.proxibanque.exception.GerantGereDejaException;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.mapper.OrganisationMapper;
import org.formation.proxibanque.repository.AgenceRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.formation.proxibanque.repository.GerantRepository;
import org.formation.proxibanque.service.IAgenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AgenceRepository agenceRepository;
    private final GerantRepository gerantRepository;
    private final ConseillerRepository conseillerRepository;

    @Override
    public AgenceDTO creerAgence() {
        Agence agence = new Agence();
        agence.setId(genererIdUnique());
        agence.setDateCreation(LocalDate.now());
        return OrganisationMapper.toDTO(agenceRepository.save(agence));
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO getAgence(String agenceId) {
        return OrganisationMapper.toDTO(trouverAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> listerAgences() {
        return agenceRepository.findAll().stream().map(OrganisationMapper::toDTO).toList();
    }

    @Override
    public AgenceDTO affecterGerant(String agenceId, Long gerantId) {
        Agence agence = trouverAgence(agenceId);
        Gerant gerant = gerantRepository.findById(gerantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Gérant", gerantId));

        if (gerant.getAgence() != null && !gerant.getAgence().getId().equals(agenceId)) {
            throw new GerantGereDejaException(gerantId, gerant.getAgence().getId());
        }

        Gerant ancien = agence.getGerant();
        if (ancien != null && !ancien.getId().equals(gerantId)) {
            ancien.setAgence(null);
        }

        agence.setGerant(gerant);
        gerant.setAgence(agence);
        return OrganisationMapper.toDTO(agence);
    }

    @Override
    public AgenceDTO affecterConseiller(String agenceId, Long conseillerId) {
        Agence agence = trouverAgence(agenceId);
        Conseiller conseiller = conseillerRepository.findById(conseillerId)
                .orElseThrow(() -> new RessourceIntrouvableException("Conseiller", conseillerId));

        Agence ancienne = conseiller.getAgence();
        if (ancienne != null && !ancienne.getId().equals(agenceId)) {
            ancienne.getConseillers().remove(conseiller);
        }

        conseiller.setAgence(agence);
        if (!agence.getConseillers().contains(conseiller)) {
            agence.getConseillers().add(conseiller);
        }
        return OrganisationMapper.toDTO(agence);
    }

    private Agence trouverAgence(String agenceId) {
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new RessourceIntrouvableException("Agence", agenceId));
    }

    private String genererIdUnique() {
        String id;
        do {
            StringBuilder sb = new StringBuilder(5);
            for (int i = 0; i < 5; i++) {
                sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
            }
            id = sb.toString();
        } while (agenceRepository.existsById(id));
        return id;
    }
}