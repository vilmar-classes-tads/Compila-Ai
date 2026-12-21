package br.edu.ifpe.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class MembroProjeto {

    private final Long id;
    private final String nome;
    private final String cpf;
    private final String funcao;
    private final int cargaHoraria;
    private final TipoVinculo tipoVinculo;
    private final List<PlanoTrabalho> planos = new ArrayList<>();

    public MembroProjeto(Long id, String nome, String cpf, String funcao,
                         int cargaHoraria, TipoVinculo tipoVinculo) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.funcao = funcao;
        this.cargaHoraria = cargaHoraria;
        this.tipoVinculo = tipoVinculo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getFuncao() {
        return funcao;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public TipoVinculo getTipoVinculo() {
        return tipoVinculo;
    }

    public List<PlanoTrabalho> getPlanos() {
        return Collections.unmodifiableList(planos);
    }

    public void adicionarPlano(PlanoTrabalho plano) {
        planos.add(plano);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MembroProjeto that = (MembroProjeto) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
