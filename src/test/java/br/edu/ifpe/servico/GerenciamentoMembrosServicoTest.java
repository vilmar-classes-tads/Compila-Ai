package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.FuncaoMembro;
import br.edu.ifpe.dominio.Membro;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;
import br.edu.ifpe.suporte.DadosDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Issue #4 - Membros e planos de trabalho")
class GerenciamentoMembrosServicoTest {

    private static final String CPF_BRUNO = DadosDeTeste.CPF_BRUNO;
    private static final byte[] PLANO_PDF = "conteudo-plano".getBytes(StandardCharsets.UTF_8);

    private SubmissaoProjetoServico submissaoServico;
    private GerenciamentoMembrosServico membrosServico;
    private Projeto rascunho;

    @BeforeEach
    void prepararBase() {
        ProjetoRepositorioMemoria.getInstancia().limpar();
        submissaoServico = new SubmissaoProjetoServico();
        membrosServico = new GerenciamentoMembrosServico();
        membrosServico.limparSequencias();
        rascunho = submissaoServico.salvarRascunho(DadosDeTeste.propostaValida());
    }

    @ParameterizedTest
    @EnumSource(FuncaoMembro.class)
    @DisplayName("CT-026 - Incluir membro na equipe")
    void ct026DeveIncluirMembroNaEquipe(FuncaoMembro funcao) {
        // Arrange
        // Ana ainda ausente; função varia conforme a linha da Wiki

        // Act
        membrosServico.adicionarMembro(rascunho.getId(), "Ana Lima", DadosDeTeste.CPF_ANA, funcao, 10);
        Projeto atualizado = submissaoServico.visualizar(rascunho.getId());

        // Assert
        List<Membro> membros = atualizado.getMembros();
        assertEquals(1, membros.size());
        assertEquals("Ana Lima", membros.get(0).getNome());
        assertEquals(DadosDeTeste.CPF_ANA_SEM_MASCARA, membros.get(0).getCpf());
        assertEquals(funcao, membros.get(0).getFuncao());
        assertEquals(10, membros.get(0).getCargaHoraria());
    }

    @Test
    @DisplayName("CT-027 - Remover vínculo de participante")
    void ct027DeveRemoverVinculoDeParticipante() {
        // Arrange
        membrosServico.adicionarMembro(
                rascunho.getId(), "Ana Lima", DadosDeTeste.CPF_ANA, FuncaoMembro.COLABORADOR, 10);
        membrosServico.adicionarMembro(
                rascunho.getId(), "Bruno Souza", CPF_BRUNO, FuncaoMembro.COLABORADOR, 8);

        // Act
        membrosServico.removerMembro(rascunho.getId(), DadosDeTeste.CPF_ANA);
        Projeto atualizado = submissaoServico.visualizar(rascunho.getId());

        // Assert
        assertEquals(1, atualizado.getMembros().size());
        assertEquals("Bruno Souza", atualizado.getMembros().get(0).getNome());
        assertTrue(atualizado.getPlanos().isEmpty());
    }

    @Test
    @DisplayName("CT-028 - Vincular o primeiro plano a um voluntário")
    void ct028DeveVincularPrimeiroPlanoAoVoluntario() {
        // Arrange
        Projeto comVoluntario = membrosServico.adicionarMembro(
                rascunho.getId(), "Ana Lima", DadosDeTeste.CPF_ANA, FuncaoMembro.VOLUNTARIO, 10);
        Membro voluntario = comVoluntario.getMembros().get(0);

        // Act
        Projeto atualizado = membrosServico.adicionarPlano(
                rascunho.getId(), DadosDeTeste.CPF_ANA, "plano.pdf", PLANO_PDF);
        PlanoTrabalho plano = atualizado.getPlanos().get(0);
        PlanoTrabalho consultado = membrosServico.consultarPlano(rascunho.getId(), plano.getId());

        // Assert
        assertEquals(1, atualizado.getPlanos().size());
        assertEquals(voluntario.getId(), plano.getMembroId());
        assertEquals("plano.pdf", consultado.getNomeArquivo());
        assertArrayEquals(PLANO_PDF, consultado.getConteudo());
    }

    @Test
    @DisplayName("CT-029 - Incluir o terceiro plano abaixo do limite")
    void ct029DeveAceitarTerceiroPlano() {
        // Arrange
        prepararPlanosExistentes(2);
        String cpfBolsista = "15350946056";
        membrosServico.adicionarMembro(rascunho.getId(), "Bolsista Novo", cpfBolsista, FuncaoMembro.BOLSISTA, 10);

        // Act
        Projeto atualizado = membrosServico.adicionarPlano(rascunho.getId(), cpfBolsista, "plano.pdf", PLANO_PDF);

        // Assert
        assertEquals(3, atualizado.getPlanos().size());
        assertTrue(atualizado.getPlanos().stream().anyMatch(plano ->
                plano.getNomeArquivo().equals("plano.pdf")
                        && atualizado.getMembros().stream()
                        .anyMatch(membro -> membro.getId().equals(plano.getMembroId())
                                && membro.getCpf().equals(cpfBolsista))));
    }

    @Test
    @DisplayName("CT-030 - Aceitar o quarto plano no limite")
    void ct030DeveAceitarQuartoPlano() {
        // Arrange
        prepararPlanosExistentes(3);
        String cpfBolsista = "15350946056";
        membrosServico.adicionarMembro(rascunho.getId(), "Bolsista Novo", cpfBolsista, FuncaoMembro.BOLSISTA, 10);

        // Act
        Projeto atualizado = membrosServico.adicionarPlano(rascunho.getId(), cpfBolsista, "plano.pdf", PLANO_PDF);

        // Assert
        assertEquals(4, atualizado.getPlanos().size());
        assertEquals(GerenciamentoMembrosServico.LIMITE_PLANOS, atualizado.getPlanos().size());
    }

    @Test
    @DisplayName("CT-031 - Bloquear o quinto plano em equipe mista")
    void ct031DeveBloquearQuintoPlano() {
        // Arrange
        prepararEquipeMistaComQuatroPlanos();
        String cpfBolsista = "15350946056";
        membrosServico.adicionarMembro(rascunho.getId(), "Bolsista Extra", cpfBolsista, FuncaoMembro.BOLSISTA, 10);
        Projeto antes = submissaoServico.visualizar(rascunho.getId());
        List<String> arquivosOriginais = antes.getPlanos().stream().map(PlanoTrabalho::getNomeArquivo).toList();

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> membrosServico.adicionarPlano(rascunho.getId(), cpfBolsista, "plano.pdf", PLANO_PDF));
        Projeto depois = submissaoServico.visualizar(rascunho.getId());

        // Assert
        assertTrue(erro.getMessage().contains("limite"));
        assertEquals(4, depois.getPlanos().size());
        assertEquals(arquivosOriginais, depois.getPlanos().stream().map(PlanoTrabalho::getNomeArquivo).toList());
    }

    private void prepararPlanosExistentes(int quantidade) {
        for (int i = 1; i <= quantidade; i++) {
            String cpf = cpfSequencial(i);
            FuncaoMembro funcao = i % 2 == 0 ? FuncaoMembro.BOLSISTA : FuncaoMembro.VOLUNTARIO;
            membrosServico.adicionarMembro(rascunho.getId(), "Participante " + i, cpf, funcao, 10);
            membrosServico.adicionarPlano(
                    rascunho.getId(),
                    cpf,
                    "plano-" + i + ".pdf",
                    ("conteudo-" + i).getBytes(StandardCharsets.UTF_8));
        }
    }

    private void prepararEquipeMistaComQuatroPlanos() {
        membrosServico.adicionarMembro(rascunho.getId(), "Bolsista 1", "10000000001", FuncaoMembro.BOLSISTA, 10);
        membrosServico.adicionarMembro(rascunho.getId(), "Bolsista 2", "10000000002", FuncaoMembro.BOLSISTA, 10);
        membrosServico.adicionarMembro(rascunho.getId(), "Voluntario 1", "10000000003", FuncaoMembro.VOLUNTARIO, 10);
        membrosServico.adicionarMembro(rascunho.getId(), "Voluntario 2", "10000000004", FuncaoMembro.VOLUNTARIO, 10);
        membrosServico.adicionarPlano(rascunho.getId(), "10000000001", "bolsista-1.pdf", "b1".getBytes(StandardCharsets.UTF_8));
        membrosServico.adicionarPlano(rascunho.getId(), "10000000002", "bolsista-2.pdf", "b2".getBytes(StandardCharsets.UTF_8));
        membrosServico.adicionarPlano(rascunho.getId(), "10000000003", "voluntario-1.pdf", "v1".getBytes(StandardCharsets.UTF_8));
        membrosServico.adicionarPlano(rascunho.getId(), "10000000004", "voluntario-2.pdf", "v2".getBytes(StandardCharsets.UTF_8));
    }

    private String cpfSequencial(int indice) {
        return "2000000000" + indice;
    }
}
