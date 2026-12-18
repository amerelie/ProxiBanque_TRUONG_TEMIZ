package org.formation.proxibanque.exception;

public class LimiteClientException extends RegleMetierException {

    public LimiteClientException(Long conseillerId, int max) {
        super("Le conseiller " + conseillerId + " gère déjà " + max + " clients (maximum atteint)");
    }
}