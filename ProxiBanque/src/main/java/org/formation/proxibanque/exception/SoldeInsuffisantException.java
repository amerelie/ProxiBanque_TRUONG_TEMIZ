package org.formation.proxibanque.exception;

public class SoldeInsuffisantException extends RegleMetierException {

    public SoldeInsuffisantException(String numeroCompte, double montant, double disponible) {
        super(String.format("Solde insuffisant sur le compte %s : montant %.2f €, disponible %.2f €",
                numeroCompte, montant, disponible));
    }
}