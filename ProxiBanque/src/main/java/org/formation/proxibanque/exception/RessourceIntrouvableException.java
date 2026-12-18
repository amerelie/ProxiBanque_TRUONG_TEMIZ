package org.formation.proxibanque.exception;

public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String ressource, Object id) {
        super(ressource + " introuvable : " + id);
    }
}