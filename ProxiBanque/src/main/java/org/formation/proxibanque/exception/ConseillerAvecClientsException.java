package org.formation.proxibanque.exception;

public class ConseillerAvecClientsException extends RegleMetierException {

    public ConseillerAvecClientsException(Long conseillerId, long nbClients) {
        super("Le conseiller " + conseillerId + " gère encore " + nbClients
                + " client(s) : réaffectez-les avant de le supprimer");
    }
}