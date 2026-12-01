package br.edu.ufersa.cinerex.features.ingresso;

import br.edu.ufersa.cinerex.features.filme.FilmeQuery;
import br.edu.ufersa.cinerex.features.ingresso.dto.IngressoCreate;
import br.edu.ufersa.cinerex.features.sala.SalaQuery;
import br.edu.ufersa.cinerex.features.sessao.SessaoQuery;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
class IngressoDomainService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    record SessaoDetalhes(String filme, String sala, String data, String horario) {}

    private final FilmeQuery filmeQuery;
    private final SalaQuery salaQuery;
    private final SessaoQuery sessaoQuery;

    public IngressoDomainService(FilmeQuery filmeQuery, SalaQuery salaQuery, SessaoQuery sessaoQuery) {
        this.filmeQuery = filmeQuery;
        this.salaQuery = salaQuery;
        this.sessaoQuery = sessaoQuery;
    }

    public BigDecimal calcularValor(IngressoCreate dto) {
        var sessao = sessaoQuery.buscar(dto.sessaoId())
                .orElseThrow(() -> new RecursoNaoEncontrado("A sessão é inexistente"));
        var filme = filmeQuery.buscar(sessao.filmeId())
                .orElseThrow(() -> new RecursoNaoEncontrado("O filme é inexistente"));
        var sala = salaQuery.buscar(sessao.salaId())
                .orElseThrow(() -> new RecursoNaoEncontrado("A sala é inexistente"));

        return filme.preco().add(sala.tipoSala().getValorExtra());
    }

    // Dados da sessão exibidos na tela de ingressos
    public SessaoDetalhes detalhar(Long sessaoId) {
        var sessao = sessaoQuery.buscar(sessaoId)
                .orElseThrow(() -> new RecursoNaoEncontrado("A sessão é inexistente"));
        var filme = filmeQuery.buscar(sessao.filmeId())
                .orElseThrow(() -> new RecursoNaoEncontrado("O filme é inexistente"));
        var sala = salaQuery.buscar(sessao.salaId())
                .orElseThrow(() -> new RecursoNaoEncontrado("A sala é inexistente"));

        String nomeSala = (sala.nome() != null && !sala.nome().isBlank())
                ? sala.nome()
                : String.format("Sala %02d", sala.numero());

        return new SessaoDetalhes(
                filme.nome(),
                nomeSala,
                sessao.inicio().format(DATA),
                sessao.inicio().format(HORA));
    }
}