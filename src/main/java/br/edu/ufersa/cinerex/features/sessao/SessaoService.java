package br.edu.ufersa.cinerex.features.sessao;

import br.edu.ufersa.cinerex.features.filme.FilmeQuery;
import br.edu.ufersa.cinerex.features.filme.dto.FilmeResponse;
import br.edu.ufersa.cinerex.features.sala.SalaQuery;
import br.edu.ufersa.cinerex.features.sala.StatusSala;
import br.edu.ufersa.cinerex.features.sala.dto.SalaResponse;
import br.edu.ufersa.cinerex.features.sessao.dto.SessaoResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
class SessaoService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final int DURACAO_PADRAO_MINUTOS = 120;

    private final FilmeQuery filmeQuery;
    private final SalaQuery salaQuery;

    public SessaoService(FilmeQuery filmeQuery, SalaQuery salaQuery) {
        this.filmeQuery = filmeQuery;
        this.salaQuery = salaQuery;
    }

    public FilmeResponse validarFilmeESala(Long filmeId, Long salaId) {
        Objects.requireNonNull(filmeId, "Filme nao pode ser null");
        Objects.requireNonNull(salaId, "Sala nao pode ser null");

        FilmeResponse filme = filmeQuery.buscar(filmeId)
                .orElseThrow(() -> new RecursoNaoEncontrado("Sessao referencia filme inexistente"));
        SalaResponse sala = salaQuery.buscar(salaId)
                .orElseThrow(() -> new RecursoNaoEncontrado("Sessao referencia sala inexistente"));

        if (sala.status() == StatusSala.MANUTENCAO) {
            throw new IllegalArgumentException("Sala em manutenção não pode receber sessões");
        }
        return filme;
    }

    public LocalDateTime resolverFim(LocalDateTime inicio, LocalDateTime fim, FilmeResponse filme) {
        if (fim != null) {
            return fim;
        }
        int duracao = (filme.duracao() != null && filme.duracao() > 0)
                ? filme.duracao()
                : DURACAO_PADRAO_MINUTOS;
        return inicio.plusMinutes(duracao);
    }

    public SessaoResponse toResponse(Sessao sessao) {
        return toResponse(sessao, new HashMap<>(), new HashMap<>());
    }

    public List<SessaoResponse> toResponseList(List<Sessao> sessoes) {
        Map<Long, String> filmesCache = new HashMap<>();
        Map<Long, String> salasCache = new HashMap<>();
        return sessoes.stream().map(s -> toResponse(s, filmesCache, salasCache)).toList();
    }

    private SessaoResponse toResponse(Sessao s, Map<Long, String> filmesCache, Map<Long, String> salasCache) {
        String nomeFilme = filmesCache.computeIfAbsent(s.getFilmeId(), id ->
                filmeQuery.buscar(id).map(FilmeResponse::nome).orElse("-"));
        String nomeSala = salasCache.computeIfAbsent(s.getSalaId(), id ->
                salaQuery.buscar(id).map(SalaResponse::nome).orElse("-"));

        return new SessaoResponse(
                s.getId(),
                s.getFilmeId(),
                s.getSalaId(),
                nomeFilme,
                nomeSala,
                s.getInicio().format(DATA),
                s.getInicio().format(HORA),
                s.getInicio(),
                s.getFim()
        );
    }
}
