package br.edu.ufersa.cinerex.features.sala;

import br.edu.ufersa.cinerex.features.sala.dto.SalaResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface SalaMapper {
    @Mapping(target = "status", source = "statusSala")
    SalaResponse toResponse(Sala sala);
}
