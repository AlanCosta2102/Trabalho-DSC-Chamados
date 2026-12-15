package com.trabalho.sistemachamadosifrn.dto.response;

public class CategoriaResponse {

    private Long id;
    private String nome;
    private String descricao;
    private Long setorId;
    private String setorNome;
    private String setorSigla;

    public CategoriaResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Long getSetorId() {
        return setorId;
    }

    public void setSetorId(Long setorId) {
        this.setorId = setorId;
    }

    public String getSetorNome() {
        return setorNome;
    }

    public void setSetorNome(String setorNome) {
        this.setorNome = setorNome;
    }

    public String getSetorSigla() {
        return setorSigla;
    }

    public void setSetorSigla(String setorSigla) {
        this.setorSigla = setorSigla;
    }
}
