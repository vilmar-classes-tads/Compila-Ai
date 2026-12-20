package br.edu.ifpe.dominio;

import java.util.Objects;

public class Membro {

    private final Long id;
    private final String nome;
    private final String cpf;
    private final FuncaoMembro funcao;
    private final int cargaHoraria;

    public Membro(Long id, String nome, String cpf, FuncaoMembro funcao, int cargaHoraria) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.funcao = funcao;
        this.cargaHoraria = cargaHoraria;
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

    public FuncaoMembro getFuncao() {
        return funcao;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Membro membro = (Membro) o;
        return Objects.equals(id, membro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
