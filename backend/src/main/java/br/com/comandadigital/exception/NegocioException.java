package br.com.comandadigital.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/** Erro de regra de negócio com status HTTP e detalhes opcionais. */
public class NegocioException extends RuntimeException {
    private final HttpStatus status;
    private final List<String> detalhes;

    public NegocioException(HttpStatus status, String mensagem) {
        this(status, mensagem, List.of());
    }

    public NegocioException(HttpStatus status, String mensagem, List<String> detalhes) {
        super(mensagem);
        this.status = status;
        this.detalhes = detalhes;
    }

    public HttpStatus getStatus() { return status; }
    public List<String> getDetalhes() { return detalhes; }

    public static NegocioException naoEncontrado(String recurso, Object id) {
        return new NegocioException(HttpStatus.NOT_FOUND, recurso + " não encontrado(a): " + id);
    }
    public static NegocioException conflito(String mensagem) {
        return new NegocioException(HttpStatus.CONFLICT, mensagem);
    }
    public static NegocioException regra(String mensagem) {
        return new NegocioException(HttpStatus.UNPROCESSABLE_ENTITY, mensagem);
    }
    public static NegocioException proibido(String mensagem) {
        return new NegocioException(HttpStatus.FORBIDDEN, mensagem);
    }
}
