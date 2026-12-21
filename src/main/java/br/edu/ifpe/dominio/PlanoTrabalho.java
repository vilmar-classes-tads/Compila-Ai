package br.edu.ifpe.dominio;

import java.util.Objects;

public class PlanoTrabalho {

    private final Long id;
    private final String nomeArquivo;
    private final byte[] conteudo;
    private final Long membroId;
    private final FuncaoMembro funcao;

    public PlanoTrabalho(Long id, String nomeArquivo, byte[] conteudo, Long membroId, FuncaoMembro funcao) {
        this.id = id;
        this.nomeArquivo = nomeArquivo;
        this.conteudo = conteudo;
        this.membroId = membroId;
        this.funcao = funcao;
    }

    public Long getId() {
        return id;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public byte[] getConteudo() {
        return conteudo;
    }

    public Long getMembroId() {
        return membroId;
    }

    public FuncaoMembro getFuncao() {
        return funcao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PlanoTrabalho plano = (PlanoTrabalho) o;
        return Objects.equals(id, plano.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
