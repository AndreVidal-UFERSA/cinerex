package br.edu.ufersa.cinerex.features.sessao;

import br.edu.ufersa.cinerex.features.sessao.dto.SessaoResponse;

import java.util.List;
import java.util.Optional;

public interface SessaoQuery {
    Optional<SessaoResponse> buscar(Long id);
    List<SessaoResponse> listarPorFilme(Long filmeId);
}
