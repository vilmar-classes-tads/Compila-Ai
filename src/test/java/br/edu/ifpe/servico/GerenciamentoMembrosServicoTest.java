package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.MembroProjeto;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.TipoVinculo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GerenciamentoMembrosServicoTest {

    private MembroProjeto membro() {
        return new MembroProjeto(1L, "Maria", TipoVinculo.BOLSISTA);
    }

    private void adicionarPlanos(GerenciamentoMembrosServico servico,
                                 MembroProjeto membro, int quantidade) {
        for (int i = 1; i <= quantidade; i++) {
            servico.adicionarPlano(membro, new PlanoTrabalho("Plano " + i));
        }
    }

    @Test
    void deveAceitarTresPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = membro();

        adicionarPlanos(servico, membro, 3);

        assertEquals(3, membro.getPlanos().size());
    }

    @Test
    void deveAceitarQuatroPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = membro();

        adicionarPlanos(servico, membro, 4);

        assertEquals(4, membro.getPlanos().size());
    }

    @Test
    void naoDevePermitirMaisDeQuatroPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = membro();
        adicionarPlanos(servico, membro, 4);

        assertThrows(IllegalStateException.class,
                () -> servico.adicionarPlano(membro, new PlanoTrabalho("Plano 5")));
        assertEquals(4, membro.getPlanos().size());
    }
}
