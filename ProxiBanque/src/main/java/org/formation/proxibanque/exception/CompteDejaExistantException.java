package org.formation.proxibanque.exception;

public class CompteDejaExistantException extends RegleMetierException {

    public CompteDejaExistantException(Long clientId, String type) {
        super("Le client " + clientId + " possède déjà un compte " + type);
    }
}