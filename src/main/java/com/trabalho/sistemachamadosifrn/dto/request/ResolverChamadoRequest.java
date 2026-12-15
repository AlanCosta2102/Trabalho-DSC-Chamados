package com.trabalho.sistemachamadosifrn.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResolverChamadoRequest {

    @NotBlank(message = "A solução do chamado é obrigatória")
    @Size(max = 2000, message = "A solução deve ter no máximo 2000 caracteres")
    private String solucao;

    public ResolverChamadoRequest() {
    }

    public String getSolucao() {
        return solucao;
    }

    public void setSolucao(String solucao) {
        this.solucao = solucao;
    }
}
