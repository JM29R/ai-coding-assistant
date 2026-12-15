package JMR.SDD.DocumentsAnalizer.keyword.controller;

import JMR.SDD.DocumentsAnalizer.keyword.service.DuplicateKeywordException;
import JMR.SDD.DocumentsAnalizer.keyword.service.InvalidKeywordException;
import JMR.SDD.DocumentsAnalizer.keyword.service.KeywordNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = KeywordController.class)
@Slf4j
public class KeywordExceptionHandler {

    private static final String CODE_KEYWORD_VACIA = "KEYWORD_VACIA";
    private static final String CODE_KEYWORD_DUPLICADA = "KEYWORD_DUPLICADA";
    private static final String CODE_KEYWORD_NO_ENCONTRADA = "KEYWORD_NO_ENCONTRADA";
    private static final String CODE_SOLICITUD_INVALIDA = "SOLICITUD_INVALIDA";
    private static final String CODE_ERROR_INTERNO = "ERROR_INTERNO";

    private static final String MENSAJE_KEYWORD_VACIA = "El texto normalizado no puede quedar vacío.";
    private static final String MENSAJE_KEYWORD_DUPLICADA = "Ya existe una keyword con ese texto normalizado.";
    private static final String MENSAJE_KEYWORD_NO_ENCONTRADA = "Keyword no encontrada.";
    private static final String MENSAJE_SOLICITUD_INVALIDA = "La solicitud no es válida.";
    private static final String MENSAJE_ERROR_INTERNO = "No fue posible completar la operación.";

    @ExceptionHandler(InvalidKeywordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidKeyword(InvalidKeywordException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(CODE_KEYWORD_VACIA, MENSAJE_KEYWORD_VACIA));
    }

    @ExceptionHandler(DuplicateKeywordException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKeyword(DuplicateKeywordException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(CODE_KEYWORD_DUPLICADA, MENSAJE_KEYWORD_DUPLICADA));
    }

    @ExceptionHandler(KeywordNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleKeywordNotFound(KeywordNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(CODE_KEYWORD_NO_ENCONTRADA, MENSAJE_KEYWORD_NO_ENCONTRADA));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMediaTypeNotSupportedException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(CODE_SOLICITUD_INVALIDA, MENSAJE_SOLICITUD_INVALIDA));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Error interno no controlado en keywords: tipo={}", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(CODE_ERROR_INTERNO, MENSAJE_ERROR_INTERNO));
    }
}
