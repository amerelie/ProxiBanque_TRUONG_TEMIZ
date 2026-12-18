package org.formation.proxibanque.exception;

public class CompteNonSoldeException extends RegleMetierException {

    public CompteNonSoldeException(String numeroCompte, double solde) {
        super(String.format("Le compte %s n'est pas soldé (solde %.2f €) : il doit être à 0 €", numeroCompte, solde));
    }
}