package br.edu.ifpe.dominio;

import java.util.Objects;

public class AnexoProjeto {

    private final Long id;
    private final String nomeArquivo;
    private final String caminho;
    private final Long projetoId;

    public AnexoProjeto(Long id, String nomeArquivo, String caminho, Long projetoId) {
        this.id = id;
        this.nomeArquivo = nomeArquivo;
        this.caminho = caminho;
        this.projetoId = projetoId;
    }

    public Long getId() {
        return id;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public String getCaminho() {
        return caminho;
    }

    public Long getProjetoId() {
        return projetoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnexoProjeto that = (AnexoProjeto) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
