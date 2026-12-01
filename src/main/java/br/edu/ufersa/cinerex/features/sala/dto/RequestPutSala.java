package br.edu.ufersa.cinerex.features.sala.dto;

import br.edu.ufersa.cinerex.features.sala.StatusSala;
import br.edu.ufersa.cinerex.features.sala.TipoSala;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RequestPutSala(
        @Positive Integer numero,
        @Size(max = 100) String nome,
        @NotNull @Positive Integer numeroAssentos,
        @NotNull TipoSala tipoSala,
        @NotNull @JsonAlias("statusSala") StatusSala status
) {
}