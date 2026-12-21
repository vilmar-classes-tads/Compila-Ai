package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosMembro;
import br.edu.ifpe.dominio.MembroProjeto;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.TipoVinculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerenciamentoMembrosServico {

    private static final int LIMITE_PLANOS = 4;

    private final List<MembroProjeto> membros = new ArrayList<>();

    public MembroProjeto adicionarMembro(Long id, DadosMembro dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados do membro são obrigatórios.");
        }
        MembroProjeto membro = new MembroProjeto(
                id,
                dados.nome(),
                dados.cpf(),
                dados.funcao(),
                dados.cargaHoraria(),
                dados.tipoVinculo());
        membros.add(membro);
        return membro;
    }

    public void removerMembro(MembroProjeto membro) {
        if (membro == null) {
            throw new IllegalArgumentException("O membro é obrigatório.");
        }
        membros.remove(membro);
    }

    public List<MembroProjeto> listarMembros() {
        return Collections.unmodifiableList(membros);
    }

    public void adicionarPlano(MembroProjeto membro, PlanoTrabalho plano) {
        if (membro == null) {
            throw new IllegalArgumentException("O membro é obrigatório.");
        }
        if (plano == null) {
            throw new IllegalArgumentException("O plano de trabalho é obrigatório.");
        }
        if (membro.getTipoVinculo() == TipoVinculo.COORDENADOR) {
            throw new IllegalStateException(
                    "Apenas bolsistas e voluntários podem ter planos de trabalho.");
        }
        if (membro.getPlanos().size() >= LIMITE_PLANOS) {
            throw new IllegalStateException(
                    "O membro já possui o limite máximo de " + LIMITE_PLANOS + " planos de trabalho.");
        }
        membro.adicionarPlano(plano);
    }
}
