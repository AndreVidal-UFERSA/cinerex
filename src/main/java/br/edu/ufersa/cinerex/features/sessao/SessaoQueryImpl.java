package br.edu.ufersa.cinerex.features.sessao;

import br.edu.ufersa.cinerex.features.sessao.dto.SessaoResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
class SessaoQueryImpl implements SessaoQuery {
    private final SessaoService service;
    private final SessaoRepository repository;

    public SessaoQueryImpl(SessaoService service, SessaoRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @Override
    public Optional<SessaoResponse> buscar(Long id) {
        return repository.findById(id).map(service::toResponse);
    }

    @Override
    public List<SessaoResponse> listarPorFilme(Long filmeId) {
        return service.toResponseList(repository.findByFilmeId(filmeId));
    }
}
