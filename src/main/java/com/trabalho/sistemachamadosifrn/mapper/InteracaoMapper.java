
package com.trabalho.sistemachamadosifrn.mapper;

import com.trabalho.sistemachamadosifrn.dto.response.InteracaoResponse;
import com.trabalho.sistemachamadosifrn.model.Interacao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InteracaoMapper {

    @Mapping(target = "chamadoId", source = "chamado.id")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNome", source = "autor.nome")
    InteracaoResponse toResponse(Interacao interacao);

    List<InteracaoResponse> toResponseList(List<Interacao> interacoes);
}
