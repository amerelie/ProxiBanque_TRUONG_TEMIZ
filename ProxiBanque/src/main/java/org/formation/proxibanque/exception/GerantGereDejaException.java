package org.formation.proxibanque.exception;

public class GerantGereDejaException extends RegleMetierException {

    public GerantGereDejaException(Long gerantId, String agenceId) {
        super("Le gérant " + gerantId + " dirige déjà l'agence " + agenceId);
    }
}