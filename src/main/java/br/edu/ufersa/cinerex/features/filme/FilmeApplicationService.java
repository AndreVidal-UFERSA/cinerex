package br.edu.ufersa.cinerex.features.filme;

import br.edu.ufersa.cinerex.features.filme.dto.FilmeResponse;
import br.edu.ufersa.cinerex.features.filme.dto.RequestPostFilme;
import br.edu.ufersa.cinerex.features.filme.dto.RequestPutFilme;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
class FilmeApplicationService {
    private final FilmeRepository repository;
    private final FilmeMapper mapper;

    public FilmeApplicationService(FilmeRepository repository, FilmeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public Long criar(RequestPostFilme requestPostFilme) {
        Filme filme = mapper.toEntity(requestPostFilme);
        Filme criado = repository.save(filme);
        return criado.getId();
    }

    @Transactional(readOnly = true)
    public List<FilmeResponse> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Optional<FilmeResponse> encontrar(long id) {
        return repository.findById(id).map(mapper::toResponse);
    }

    @Transactional
    public void atualizarTotal(long id, RequestPutFilme mudancas) {
        Filme filme = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Filme com id " + id + " não encontrado"));
        filme.alterarNome(mudancas.nome());
        filme.alterarClassificacao(mudancas.classificacao());
        filme.alterarAno(mudancas.ano());
        filme.alterarDiretor(mudancas.diretor());
        filme.alterarPreco(mudancas.preco());
        // PUT substitui o recurso por completo: o front envia todos os campos,
        // então valores nulos/limpos também devem ser persistidos.
        filme.alterarDuracao(mudancas.duracao());
        filme.alterarDescricao(mudancas.descricao());
        filme.alterarGenero(mudancas.genero());
        filme.alterarDistribuicao(mudancas.distribuicao());
        filme.alterarFoto(mudancas.foto());
        repository.save(filme);
    }

    @Transactional
    public void removerFilme(long id) {
        if (!repository.existsById(id))
            throw new RecursoNaoEncontrado("Filme com id " + id + " não encontrado");
        repository.deleteById(id);
    }
}