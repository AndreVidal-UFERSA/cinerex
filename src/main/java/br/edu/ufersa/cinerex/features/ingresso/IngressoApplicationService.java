package br.edu.ufersa.cinerex.features.ingresso;

import br.edu.ufersa.cinerex.features.ingresso.IngressoDomainService.SessaoDetalhes;
import br.edu.ufersa.cinerex.features.ingresso.dto.IngressoCreate;
import br.edu.ufersa.cinerex.features.ingresso.dto.IngressoResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
class IngressoApplicationService {
    private final IngressoRepository repository;
    private final IngressoDomainService ingressoDomainService;

    public IngressoApplicationService(IngressoRepository repository, IngressoDomainService ingressoDomainService) {
        this.repository = repository;
        this.ingressoDomainService = ingressoDomainService;
    }

    @Transactional
    public IngressoResponse criar(IngressoCreate ingressoCreate) {
        BigDecimal valor = ingressoDomainService.calcularValor(ingressoCreate);
        boolean meia = Boolean.TRUE.equals(ingressoCreate.meia());
        Ingresso ingresso = new Ingresso(ingressoCreate.sessaoId(), valor, meia);
        return toResponse(repository.save(ingresso), new HashMap<>());
    }

    @Transactional(readOnly = true)
    public List<IngressoResponse> listar() {
        Map<Long, SessaoDetalhes> cache = new HashMap<>(); // evita N+1 consultas por sessão
        return repository.findAll().stream().map(i -> toResponse(i, cache)).toList();
    }

    @Transactional(readOnly = true)
    public IngressoResponse encontrar(long id) {
        return toResponse(buscar(id), new HashMap<>());
    }

    @Transactional
    public void cancelar(long id) {
        buscar(id).cancelar();
    }

    @Transactional
    public void utilizar(long id) {
        buscar(id).utilizar();
    }

    private Ingresso buscar(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Ingresso não encontrado"));
    }

    private IngressoResponse toResponse(Ingresso i, Map<Long, SessaoDetalhes> cache) {
        SessaoDetalhes d = cache.computeIfAbsent(i.getSessaoId(), sid -> {
            try {
                return ingressoDomainService.detalhar(sid);
            } catch (RecursoNaoEncontrado e) { // sessão/filme/sala removidos: não derruba a listagem
                return new SessaoDetalhes("-", "-", "-", "-");
            }
        });
        return new IngressoResponse(
                i.getId(),
                String.valueOf(i.getSessaoId()),
                d.filme(), d.data(), d.horario(), d.sala(),
                i.getMeia() ? "Meia" : "Inteira",
                i.getValor(),
                i.getStatus().getRotulo());
    }
}