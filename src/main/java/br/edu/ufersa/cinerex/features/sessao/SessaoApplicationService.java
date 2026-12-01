package br.edu.ufersa.cinerex.features.sessao;

import br.edu.ufersa.cinerex.features.filme.dto.FilmeResponse;
import br.edu.ufersa.cinerex.features.sessao.dto.RequestPostSessao;
import br.edu.ufersa.cinerex.features.sessao.dto.RequestPutSessao;
import br.edu.ufersa.cinerex.features.sessao.dto.SessaoResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
class SessaoApplicationService {
    private final SessaoRepository repository;
    private final SessaoService service;

    public SessaoApplicationService(SessaoRepository repository, SessaoService service) {
        this.repository = repository;
        this.service = service;
    }

    @Transactional
    public SessaoResponse criar(RequestPostSessao requestPostSessao) {
        FilmeResponse filme = service.validarFilmeESala(requestPostSessao.filmeId(), requestPostSessao.salaId());
        LocalDateTime fim = service.resolverFim(requestPostSessao.inicio(), requestPostSessao.fim(), filme);
        Sessao sessao = new Sessao(
                requestPostSessao.filmeId(),
                requestPostSessao.salaId(),
                requestPostSessao.inicio(),
                fim
        );
        return service.toResponse(repository.save(sessao));
    }

    @Transactional(readOnly = true)
    public List<SessaoResponse> listar() {
        return service.toResponseList(repository.findAll());
    }

    @Transactional(readOnly = true)
    public List<SessaoResponse> listarPorFilme(Long filmeId) {
        return service.toResponseList(repository.findByFilmeId(filmeId));
    }

    @Transactional(readOnly = true)
    public Optional<SessaoResponse> buscar(Long id) {
        return repository.findById(id).map(service::toResponse);
    }

    @Transactional
    public SessaoResponse atualizarTotal(Long id, RequestPutSessao requestPutSessao) {
        Sessao sessao = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Sessao com ID fornecido nao encontrado"));
        FilmeResponse filme = service.validarFilmeESala(requestPutSessao.filmeId(), requestPutSessao.salaId());
        LocalDateTime fim = service.resolverFim(requestPutSessao.inicio(), requestPutSessao.fim(), filme);
        sessao.atualizar(
                requestPutSessao.filmeId(),
                requestPutSessao.salaId(),
                requestPutSessao.inicio(),
                fim
        );
        return service.toResponse(repository.save(sessao));
    }

    @Transactional
    public void deletar(Long id) {
        Sessao sessao = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Sessao com ID fornecido nao encontrado"));
        repository.delete(sessao);
    }
}
