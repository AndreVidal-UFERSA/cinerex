package br.edu.ufersa.cinerex.features.sessao.dto;

import java.time.LocalDateTime;

public record SessaoResponse(
        Long id,
        Long filmeId,
        Long salaId,
        String filme,
        String sala,
        String data,
        String horario,
        LocalDateTime inicio,
        LocalDateTime fim
) {}
