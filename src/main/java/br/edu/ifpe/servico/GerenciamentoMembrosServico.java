package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.MembroProjeto;
import br.edu.ifpe.dominio.PlanoTrabalho;

public class GerenciamentoMembrosServico {

    private static final int LIMITE_PLANOS = 4;

    public void adicionarPlano(MembroProjeto membro, PlanoTrabalho plano) {
        if (membro == null) {
            throw new IllegalArgumentException("O membro é obrigatório.");
        }
        if (plano == null) {
            throw new IllegalArgumentException("O plano de trabalho é obrigatório.");
        }
        if (membro.getPlanos().size() >= LIMITE_PLANOS) {
            throw new IllegalStateException(
                    "O membro já possui o limite máximo de " + LIMITE_PLANOS + " planos de trabalho.");
        }
        membro.adicionarPlano(plano);
    }
}
