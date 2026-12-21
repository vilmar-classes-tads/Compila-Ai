package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosProjeto;
import br.edu.ifpe.dominio.Ods;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;
import br.edu.ifpe.dominio.excecao.ProjetoNaoEditavelException;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;
import br.edu.ifpe.suporte.DadosDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Issue #3 - Submissão de projetos")
class SubmissaoProjetoServicoTest {

    private SubmissaoProjetoServico servico;

    @BeforeEach
    void prepararBase() {
        ProjetoRepositorioMemoria.getInstancia().limpar();
        servico = new SubmissaoProjetoServico();
    }

    @Test
    @DisplayName("CT-016 V1 - Recusar submissão sem ODS")
    void ct016V1DeveRecusarSubmissaoSemOds() {
        // Arrange
        DadosProjeto dados = DadosDeTeste.proposta(Set.of(), true);

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> servico.submeter(dados));

        // Assert
        assertTrue(erro.getMessage().contains("ODS"));
        assertTrue(ProjetoRepositorioMemoria.getInstancia().listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-016 V2 - Submeter proposta com ODS 4")
    void ct016V2DeveSubmeterComOds4() {
        // Arrange
        DadosProjeto dados = DadosDeTeste.proposta(Set.of(Ods.ODS_4), true);

        // Act
        Projeto projeto = servico.submeter(dados);

        // Assert
        assertEquals(StatusProjeto.SUBMETIDO, projeto.getStatus());
        assertEquals(Set.of(Ods.ODS_4), projeto.getOds());
        assertEquals(1, ProjetoRepositorioMemoria.getInstancia().listarTodos().size());
    }

    @Test
    @DisplayName("CT-016 V3 - Submeter proposta com ODS 4 e 10")
    void ct016V3DeveSubmeterComDoisOds() {
        // Arrange
        DadosProjeto dados = DadosDeTeste.proposta(Set.of(Ods.ODS_4, Ods.ODS_10), true);

        // Act
        Projeto projeto = servico.submeter(dados);

        // Assert
        assertEquals(StatusProjeto.SUBMETIDO, projeto.getStatus());
        assertEquals(Set.of(Ods.ODS_4, Ods.ODS_10), projeto.getOds());
    }

    @Test
    @DisplayName("CT-017 V1 - Impedir submissão sem título")
    void ct017V1DeveImpedirSubmissaoSemTitulo() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                null, "Oficinas de informática", List.of("educação", "tecnologia"),
                "comunidade externa", "Educação", "Recife", Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-017 V2 - Impedir submissão sem resumo")
    void ct017V2DeveImpedirSubmissaoSemResumo() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                "Inclusão Digital", " ", List.of("educação", "tecnologia"),
                "comunidade externa", "Educação", "Recife", Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-017 V3 - Impedir submissão sem palavras-chave")
    void ct017V3DeveImpedirSubmissaoSemPalavrasChave() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                "Inclusão Digital", "Oficinas de informática", List.of(),
                "comunidade externa", "Educação", "Recife", Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-017 V4 - Impedir submissão sem público-alvo")
    void ct017V4DeveImpedirSubmissaoSemPublicoAlvo() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                "Inclusão Digital", "Oficinas de informática", List.of("educação", "tecnologia"),
                null, "Educação", "Recife", Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-017 V5 - Impedir submissão sem área temática")
    void ct017V5DeveImpedirSubmissaoSemArea() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                "Inclusão Digital", "Oficinas de informática", List.of("educação", "tecnologia"),
                "comunidade externa", "", "Recife", Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-017 V6 - Impedir submissão sem campus")
    void ct017V6DeveImpedirSubmissaoSemCampus() {
        assertDadoBasicoAusente(DadosDeTeste.proposta(
                "Inclusão Digital", "Oficinas de informática", List.of("educação", "tecnologia"),
                "comunidade externa", "Educação", null, Set.of(Ods.ODS_4), true));
    }

    @Test
    @DisplayName("CT-018 - Salvar rascunho sem aceite do termo")
    void ct018DeveSalvarRascunhoSemAceiteDoTermo() {
        // Arrange
        DadosProjeto dados = DadosDeTeste.proposta(Set.of(Ods.ODS_4), false);

        // Act
        Projeto projeto = servico.salvarRascunho(dados);

        // Assert
        assertEquals(StatusProjeto.RASCUNHO, projeto.getStatus());
        assertEquals(StatusProjeto.RASCUNHO, servico.visualizar(projeto.getId()).getStatus());
    }

    @Test
    @DisplayName("CT-019 - Bloquear submissão sem aceite do termo")
    void ct019DeveBloquearSubmissaoSemAceiteDoTermo() {
        // Arrange
        DadosProjeto dados = DadosDeTeste.proposta(Set.of(Ods.ODS_4), false);

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> servico.submeter(dados));

        // Assert
        assertTrue(erro.getMessage().contains("Termo"));
        assertTrue(ProjetoRepositorioMemoria.getInstancia().listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-020 - Editar rascunho e manter o estado")
    void ct020DeveEditarRascunhoMantendoEstado() {
        // Arrange
        Projeto rascunho = servico.salvarRascunho(DadosDeTeste.propostaValida());
        DadosProjeto atualizado = DadosDeTeste.propostaComTitulo("Inclusão II");

        // Act
        Projeto editado = servico.editar(rascunho.getId(), atualizado);

        // Assert
        assertEquals("Inclusão II", editado.getTitulo());
        assertEquals(StatusProjeto.RASCUNHO, editado.getStatus());
        assertEquals("Inclusão II", servico.visualizar(rascunho.getId()).getTitulo());
    }

    @Test
    @DisplayName("CT-021 - Permitir edição durante a correção")
    void ct021DevePermitirEdicaoDuranteCorrecao() {
        // Arrange
        Projeto emCorrecao = ProjetoRepositorioMemoria.getInstancia().criarComId(new Projeto(
                null,
                "Inclusão Digital",
                "Oficinas de informática",
                List.of("educação", "tecnologia"),
                "comunidade externa",
                "Educação",
                "Recife",
                Set.of(Ods.ODS_4),
                true,
                StatusProjeto.CORRECAO,
                List.of()));

        // Act
        Projeto editado = servico.editar(emCorrecao.getId(), DadosDeTeste.propostaComTitulo("Inclusão II"));

        // Assert
        assertEquals("Inclusão II", editado.getTitulo());
        assertEquals(StatusProjeto.CORRECAO, editado.getStatus());
    }

    @Test
    @DisplayName("CT-022 - Manter projeto submetido em modo de leitura")
    void ct022DeveBloquearEdicaoDeProjetoSubmetido() {
        // Arrange
        Projeto submetido = servico.submeter(DadosDeTeste.propostaValida());

        // Act
        Projeto lido = servico.visualizar(submetido.getId());
        assertThrows(
                ProjetoNaoEditavelException.class,
                () -> servico.editar(submetido.getId(), DadosDeTeste.propostaComTitulo("Inclusão II")));

        // Assert
        assertEquals("Inclusão Digital", lido.getTitulo());
        assertEquals("Inclusão Digital", servico.visualizar(submetido.getId()).getTitulo());
        assertEquals(StatusProjeto.SUBMETIDO, servico.visualizar(submetido.getId()).getStatus());
    }

    @Test
    @DisplayName("CT-023 V1 - Submeter rascunho mantendo o mesmo identificador")
    void ct023V1DeveSubmeterRascunhoComMesmoId() {
        // Arrange
        Projeto rascunho = servico.salvarRascunho(DadosDeTeste.proposta(Set.of(Ods.ODS_4), false));
        DadosProjeto envio = DadosDeTeste.propostaValida();

        // Act
        Projeto submetido = servico.submeterExistente(rascunho.getId(), envio);

        // Assert
        assertEquals(rascunho.getId(), submetido.getId());
        assertEquals(StatusProjeto.SUBMETIDO, submetido.getStatus());
        assertEquals(1, ProjetoRepositorioMemoria.getInstancia().listarTodos().size());
    }

    @Test
    @DisplayName("CT-023 V2 - Reenviar projeto em correção mantendo o mesmo identificador")
    void ct023V2DeveReenviarProjetoEmCorrecaoComMesmoId() {
        // Arrange
        Projeto emCorrecao = ProjetoRepositorioMemoria.getInstancia().criarComId(new Projeto(
                null,
                "Inclusão Digital",
                "Oficinas de informática",
                List.of("educação", "tecnologia"),
                "comunidade externa",
                "Educação",
                "Recife",
                Set.of(Ods.ODS_4),
                true,
                StatusProjeto.CORRECAO,
                List.of()));

        // Act
        Projeto reenviado = servico.submeterExistente(emCorrecao.getId(), DadosDeTeste.propostaValida());

        // Assert
        assertEquals(emCorrecao.getId(), reenviado.getId());
        assertEquals(StatusProjeto.SUBMETIDO, reenviado.getStatus());
        assertEquals(1, ProjetoRepositorioMemoria.getInstancia().listarTodos().size());
    }

    @Test
    @DisplayName("CT-024 - Impedir reenvio de projeto já submetido")
    void ct024DeveImpedirReenvioDeProjetoSubmetido() {
        // Arrange
        Projeto submetido = servico.submeter(DadosDeTeste.propostaValida());

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> servico.submeterExistente(submetido.getId(), DadosDeTeste.propostaValida()));

        // Assert
        assertTrue(erro.getMessage().contains("já submetido"));
        assertEquals(1, ProjetoRepositorioMemoria.getInstancia().listarTodos().size());
        assertEquals(StatusProjeto.SUBMETIDO, servico.visualizar(submetido.getId()).getStatus());
    }

    @Test
    @DisplayName("CT-025 - Consultar projeto inexistente no serviço")
    void ct025DeveInformarProjetoInexistente() {
        // Arrange
        servico.submeter(DadosDeTeste.propostaValida());

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> servico.visualizar(99999L));

        // Assert
        assertTrue(erro.getMessage().contains("não encontrado"));
        assertEquals(1, ProjetoRepositorioMemoria.getInstancia().listarTodos().size());
    }

    private void assertDadoBasicoAusente(DadosProjeto dados) {
        // Arrange já recebido

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> servico.submeter(dados));

        // Assert
        assertTrue(erro.getMessage().contains("obrigatórios"));
        assertTrue(ProjetoRepositorioMemoria.getInstancia().listarTodos().isEmpty());
    }
}
