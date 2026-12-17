package x.team.loco_crew_dispatcher.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import x.team.loco_crew_dispatcher.exception.position.PositionNotFoundException;
import x.team.loco_crew_dispatcher.exception.user.AccessDeniedException;
import x.team.loco_crew_dispatcher.exception.user.UserAlreadyExistException;
import x.team.loco_crew_dispatcher.exception.user.UserNotFoundException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

//region .:: User Exceptions :::

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> userNotFound(UserNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> accessDenied(AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UserAlreadyExistException.class)
    public ResponseEntity<?> userAlreadyExist(UserAlreadyExistException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        String dateError = ex.getBindingResult().getFieldErrors().stream()
                .filter(e -> "dateOfEmployment".equals(e.getField()))
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse(null);

        if (dateError != null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", dateError));
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Ошибка валидации"));
    }

//endregion

//region .:: Position Exceptions :::

    @ExceptionHandler(PositionNotFoundException.class)
    public ResponseEntity<?> positionNotFound(PositionNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

//endregion

}
