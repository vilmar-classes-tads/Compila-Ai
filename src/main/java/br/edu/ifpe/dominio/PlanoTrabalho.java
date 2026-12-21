package br.edu.ifpe.dominio;

import java.util.Objects;

public class PlanoTrabalho {

    private final Long id;
    private final String descricao;

    public PlanoTrabalho(String descricao) {
        this(null, descricao);
    }

    public PlanoTrabalho(Long id, String descricao) {
        this.id = id;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlanoTrabalho that = (PlanoTrabalho) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
