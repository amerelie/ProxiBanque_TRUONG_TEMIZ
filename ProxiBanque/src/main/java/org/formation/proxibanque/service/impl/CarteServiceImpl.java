package org.formation.proxibanque.service.impl;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CarteDTO;
import org.formation.proxibanque.dto.CarteRequestDTO;
import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.exception.CarteNonAutoriseeException;
import org.formation.proxibanque.exception.RessourceIntrouvableException;
import org.formation.proxibanque.mapper.CompteMapper;
import org.formation.proxibanque.repository.CarteBancaireRepository;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.CompteRepository;
import org.formation.proxibanque.service.ICarteService;
import org.formation.proxibanque.service.NumeroGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CarteServiceImpl implements ICarteService {

    private static final int VALIDITE_ANNEES = 3;

    private final CarteBancaireRepository carteRepository;
    private final CompteRepository compteRepository;
    private final ClientRepository clientRepository;
    private final NumeroGenerator numeroGenerator;

    @Override
    public CarteDTO associerCarte(Long compteId, CarteRequestDTO dto) {
        Compte compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte", compteId));

        // Règle : une carte bancaire n'est adossée qu'à un compte courant
        if (!(compte instanceof CompteCourant courant)) {
            throw new CarteNonAutoriseeException("Une carte ne peut être associée qu'à un compte courant");
        }

        CarteBancaire carte = new CarteBancaire();
        carte.setNumero(numeroGenerator.numeroCarte());
        carte.setType(dto.type());
        carte.setDateExpiration(LocalDate.now().plusYears(VALIDITE_ANNEES));
        carte.setActive(true);
        carte.setCompte(courant);
        carte.setClient(courant.getClient());
        courant.getClient().getCartes().add(carte);

        return CompteMapper.toDTO(carteRepository.save(carte));
    }

    @Override
    public CarteDTO desactiverCarte(Long carteId) {
        CarteBancaire carte = trouverCarte(carteId);
        carte.desactiver();
        return CompteMapper.toDTO(carte);
    }

    @Override
    @Transactional(readOnly = true)
    public CarteDTO getCarte(Long carteId) {
        return CompteMapper.toDTO(trouverCarte(carteId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarteDTO> listerCartesClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new RessourceIntrouvableException("Client", clientId);
        }
        return carteRepository.findByClientId(clientId).stream()
                .map(CompteMapper::toDTO)
                .toList();
    }

    private CarteBancaire trouverCarte(Long id) {
        return carteRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Carte", id));
    }
}