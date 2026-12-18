package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.VirementDTO;
import org.formation.proxibanque.entity.Virement;

public final class VirementMapper {

    private VirementMapper() {
    }

    public static VirementDTO toDTO(Virement v) {
        return new VirementDTO(
                v.getId(),
                v.getMontant(),
                v.getDate(),
                v.getLibelle(),
                v.getNumeroCompteDebit(),
                v.getNumeroCompteCredit()
        );
    }
}