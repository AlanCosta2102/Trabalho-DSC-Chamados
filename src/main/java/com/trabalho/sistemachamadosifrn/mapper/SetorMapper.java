package com.trabalho.sistemachamadosifrn.mapper;

import com.trabalho.sistemachamadosifrn.dto.request.CriarSetorRequest;
import com.trabalho.sistemachamadosifrn.dto.response.SetorResponse;
import com.trabalho.sistemachamadosifrn.model.Setor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SetorMapper {

    SetorResponse toResponse(Setor setor);

    List<SetorResponse> toResponseList(List<Setor> setores);

    @Mapping(target = "id", ignore = true)
    Setor toEntity(CriarSetorRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(
            CriarSetorRequest request,
            @MappingTarget Setor setor
    );
}
