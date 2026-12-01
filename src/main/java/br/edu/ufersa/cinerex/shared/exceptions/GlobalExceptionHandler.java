package br.edu.ufersa.cinerex.shared.exceptions;

import br.edu.ufersa.cinerex.features.ingresso.MudancaIndevidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler (MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Um ou mais campos estão inválidos. Corrija e tente novamente.");
        problem.setType(URI.create("about:blank"));
        problem.setTitle("Erro de validação nos dados de entrada");
        problem.setProperty("timestamp", Instant.now());
        Map<String, String> camposComErro = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()){
            camposComErro.put(fe.getField(), fe.getDefaultMessage());
        }
        problem.setProperty("erros", camposComErro);
        return problem;
    }

    @ExceptionHandler (HttpMessageNotReadableException.class)
    public ProblemDetail tratarMessagemIlegivel(HttpMessageNotReadableException ex){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "O corpo da requisição é inválido ou contém dados mal formatados. Verifique os dados.");
        problem.setType(URI.create("about:blank"));
        problem.setTitle("Corpo da requisição é ilegível");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler (RecursoNaoEncontrado.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontrado ex){
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler (RecursoJaExiste.class)
    public ProblemDetail tratarJaExiste(RecursoJaExiste ex){
        return problema(HttpStatus.CONFLICT, "Recurso já existe", ex.getMessage());
    }

    // Ex.: cancelar um ingresso já utilizado
    @ExceptionHandler (MudancaIndevidaException.class)
    public ProblemDetail tratarMudancaIndevida(MudancaIndevidaException ex){
        return problema(HttpStatus.CONFLICT, "Operação não permitida", ex.getMessage());
    }

    // Validações das entidades (senha curta, valor inválido etc.)
    @ExceptionHandler (IllegalArgumentException.class)
    public ProblemDetail tratarArgumentoInvalido(IllegalArgumentException ex){
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos", ex.getMessage());
    }

    @ExceptionHandler (BadCredentialsException.class)
    public ProblemDetail tratarCredenciais(BadCredentialsException ex){
        return problema(HttpStatus.UNAUTHORIZED, "Falha no login", "Email ou senha inválidos");
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(titulo);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}