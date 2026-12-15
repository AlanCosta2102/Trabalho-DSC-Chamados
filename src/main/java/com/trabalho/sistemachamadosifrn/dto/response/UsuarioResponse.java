package com.trabalho.sistemachamadosifrn.dto.response;

import com.trabalho.sistemachamadosifrn.model.enums.TipoUsuario;

public class UsuarioResponse {

    private Long id;
    private String nome;
    private String email;
    private String matricula;
    private TipoUsuario tipo;
    private Long setorId;
    private String setorNome;
    private boolean ativo;

    public UsuarioResponse() {
    }

    // Getters e Setters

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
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

    public boolean isAtivo(){ return ativo;}

    public void setAtivo(boolean ativo){this.ativo = ativo;}
}
