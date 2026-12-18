package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotNull;
import org.formation.proxibanque.entity.enums.TypeCarte;

public record CarteRequestDTO(
        @NotNull TypeCarte type
) {
}