package org.formation.proxibanque.exception;

import org.formation.proxibanque.dto.ErreurDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(RessourceIntrouvableException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException e) {
        return erreur(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    /** Champs invalides (@NotBlank, @Pattern...) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return erreur(HttpStatus.BAD_REQUEST, msg);
    }

    /** JSON illisible ou valeur d'enum inconnue dans le body (ex: "MASTERCARD") */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDTO> jsonInvalide(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof InvalidFormatException ife && ife.getTargetType().isEnum()) {
            String champ = ife.getPath().isEmpty() ? "valeur" : ife.getPath().getLast().getPropertyName();
            return erreur(HttpStatus.BAD_REQUEST,
                    champ + " : '" + ife.getValue() + "' invalide, valeurs acceptées : "
                            + valeursEnum(ife.getTargetType()));
        }
        return erreur(HttpStatus.BAD_REQUEST, "Corps de requête JSON invalide");
    }

    /** Paramètre d'URL du mauvais type (ex: ?type=XXX, /clients/abc) */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDTO> typeParametre(MethodArgumentTypeMismatchException e) {
        Class<?> type = e.getRequiredType();
        String msg = e.getName() + " : '" + e.getValue() + "' invalide";
        if (type != null && type.isEnum()) {
            msg += ", valeurs acceptées : " + valeursEnum(type);
        }
        return erreur(HttpStatus.BAD_REQUEST, msg);
    }

    private String valeursEnum(Class<?> enumType) {
        return Arrays.toString(enumType.getEnumConstants());
    }

    private ResponseEntity<ErreurDTO> erreur(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErreurDTO(status.value(), message, LocalDateTime.now()));
    }
}