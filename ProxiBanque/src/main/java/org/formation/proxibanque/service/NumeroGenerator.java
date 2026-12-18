package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.repository.CarteBancaireRepository;
import org.formation.proxibanque.repository.CompteRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Génère des numéros uniques de compte (11 chiffres) et de carte (16 chiffres). */
@Component
@RequiredArgsConstructor
public class NumeroGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final CompteRepository compteRepository;
    private final CarteBancaireRepository carteRepository;

    public String numeroCompte() {
        String n;
        do {
            n = chiffres(11);
        } while (compteRepository.existsByNumeroCompte(n));
        return n;
    }

    public String numeroCarte() {
        String n;
        do {
            n = "4" + chiffres(15);
        } while (carteRepository.existsByNumero(n));
        return n;
    }

    private String chiffres(int longueur) {
        StringBuilder sb = new StringBuilder(longueur);
        for (int i = 0; i < longueur; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}