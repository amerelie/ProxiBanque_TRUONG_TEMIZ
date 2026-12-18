package org.formation.proxibanque.dto;

import java.time.LocalDateTime;

public record ErreurDTO(
        int status,
        String message,
        LocalDateTime date
) {
}