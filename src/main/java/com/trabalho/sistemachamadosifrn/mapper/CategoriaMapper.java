
package com.trabalho.sistemachamadosifrn.mapper;

import com.trabalho.sistemachamadosifrn.dto.request.CriarCategoriaRequest;
import com.trabalho.sistemachamadosifrn.dto.response.CategoriaResponse;
import com.trabalho.sistemachamadosifrn.model.Categoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "setorId", source = "setor.id")
    @Mapping(target = "setorNome", source = "setor.nome")
    @Mapping(target = "setorSigla", source = "setor.sigla")
    CategoriaResponse toResponse(Categoria categoria);

    List<CategoriaResponse> toResponseList(List<Categoria> categorias);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setor", ignore = true)
    Categoria toEntity(CriarCategoriaRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setor", ignore = true)
    void updateEntity(
            CriarCategoriaRequest request,
            @MappingTarget Categoria categoria
    );
}
