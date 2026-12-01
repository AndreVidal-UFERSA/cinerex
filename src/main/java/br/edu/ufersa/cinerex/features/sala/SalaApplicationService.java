package br.edu.ufersa.cinerex.features.sala;

import br.edu.ufersa.cinerex.features.sala.dto.RequestPostSala;
import br.edu.ufersa.cinerex.features.sala.dto.RequestPutSala;
import br.edu.ufersa.cinerex.features.sala.dto.SalaResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoJaExiste;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
class SalaApplicationService {
    private final SalaRepository repository;
    private final SalaMapper mapper;

    public SalaApplicationService(SalaRepository repository, SalaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public SalaResponse criar(RequestPostSala requestPostSala) {
        Integer numero = requestPostSala.numero() != null
                ? requestPostSala.numero()
                : repository.findMaxNumero() + 1;

        if (repository.existsByNumero(numero))
            throw new RecursoJaExiste("Sala com numero " + numero + " ja existe");

        Sala sala = new Sala(
                numero,
                requestPostSala.nome(),
                requestPostSala.numeroAssentos(),
                requestPostSala.tipoSala(),
                requestPostSala.status()
        );
        return mapper.toResponse(repository.save(sala));
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Optional<SalaResponse> encontrar(long id) {
        return repository.findById(id).map(mapper::toResponse);
    }

    @Transactional
    public SalaResponse atualizarTotal(long id, RequestPutSala mudancas) {
        Sala sala = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Sala com id " + id + " nao encontrada"));

        Integer numero = mudancas.numero() != null ? mudancas.numero() : sala.getNumero();
        boolean numeroMudou = !numero.equals(sala.getNumero());
        if (numeroMudou && repository.existsByNumero(numero))
            throw new RecursoJaExiste("Sala com numero " + numero + " ja existe");

        sala.alterarNumero(numero);
        if (mudancas.nome() != null) {
            sala.alterarNome(mudancas.nome());
        }
        sala.alterarNumeroAssentos(mudancas.numeroAssentos());
        sala.alterarTipoSala(mudancas.tipoSala());
        sala.alterarStatusSala(mudancas.status());
        return mapper.toResponse(repository.save(sala));
    }

    @Transactional
    public void removerSala(long id) {
        if (!repository.existsById(id))
            throw new RecursoNaoEncontrado("Sala com id " + id + " nao encontrada");
        repository.deleteById(id);
    }
}