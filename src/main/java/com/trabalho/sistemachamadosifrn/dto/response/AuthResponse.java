package com.trabalho.sistemachamadosifrn.dto.response;

public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private String nome;
    private String email;
    private String tipo;

    public AuthResponse() {
    }

    public AuthResponse(
            String accessToken,
            String tokenType,
            String nome,
            String email,
            String tipo
    ) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.nome = nome;
        this.email = email;
        this.tipo = tipo;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
