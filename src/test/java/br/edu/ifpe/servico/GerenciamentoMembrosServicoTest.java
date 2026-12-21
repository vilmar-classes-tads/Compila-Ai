package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosMembro;
import br.edu.ifpe.dominio.MembroProjeto;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.TipoVinculo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GerenciamentoMembrosServicoTest {

    private DadosMembro dados(String nome, TipoVinculo vinculo) {
        return new DadosMembro(nome, "123.456.789-00", "Desenvolvedor", 20, vinculo);
    }

    private void adicionarPlanos(GerenciamentoMembrosServico servico,
                                 MembroProjeto membro, int quantidade) {
        for (int i = 1; i <= quantidade; i++) {
            servico.adicionarPlano(membro, new PlanoTrabalho("Plano " + i));
        }
    }

    @Test
    void deveAdicionarMembroComCpfFuncaoECargaHoraria() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = servico.adicionarMembro(1L, dados("Maria", TipoVinculo.BOLSISTA));

        assertNotNull(membro);
        assertEquals("Maria", membro.getNome());
        assertEquals("123.456.789-00", membro.getCpf());
        assertEquals("Desenvolvedor", membro.getFuncao());
        assertEquals(20, membro.getCargaHoraria());
    }

    @Test
    void deveRemoverMembro() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = servico.adicionarMembro(1L, dados("Maria", TipoVinculo.BOLSISTA));

        servico.removerMembro(membro);

        assertTrue(servico.listarMembros().isEmpty());
    }

    @Test
    void deveAceitarTresPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = servico.adicionarMembro(1L, dados("Maria", TipoVinculo.BOLSISTA));

        adicionarPlanos(servico, membro, 3);

        assertEquals(3, membro.getPlanos().size());
    }

    @Test
    void deveAceitarQuatroPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = servico.adicionarMembro(1L, dados("Maria", TipoVinculo.BOLSISTA));

        adicionarPlanos(servico, membro, 4);

        assertEquals(4, membro.getPlanos().size());
    }

    @Test
    void naoDevePermitirMaisDeQuatroPlanosDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto membro = servico.adicionarMembro(1L, dados("Maria", TipoVinculo.BOLSISTA));
        adicionarPlanos(servico, membro, 4);

        assertThrows(IllegalStateException.class,
                () -> servico.adicionarPlano(membro, new PlanoTrabalho("Plano 5")));
        assertEquals(4, membro.getPlanos().size());
    }

    @Test
    void coordenadorNaoPodeTerPlanoDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto coordenador = servico.adicionarMembro(1L,
                dados("João", TipoVinculo.COORDENADOR));

        assertThrows(IllegalStateException.class,
                () -> servico.adicionarPlano(coordenador, new PlanoTrabalho("Plano 1")));
    }

    @Test
    void voluntarioPodeTerPlanoDeTrabalho() {
        GerenciamentoMembrosServico servico = new GerenciamentoMembrosServico();
        MembroProjeto voluntario = servico.adicionarMembro(1L,
                dados("Ana", TipoVinculo.VOLUNTARIO));

        servico.adicionarPlano(voluntario, new PlanoTrabalho("Plano 1"));

        assertEquals(1, voluntario.getPlanos().size());
    }
}
