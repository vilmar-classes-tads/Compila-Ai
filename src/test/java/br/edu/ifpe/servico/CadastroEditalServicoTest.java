package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.Edital;
import br.edu.ifpe.repositorio.EditalRepositorioMemoria;
import br.edu.ifpe.suporte.DadosDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Issue #2 - Gerenciamento de editais")
class CadastroEditalServicoTest {

    private CadastroEditalServico servico;

    @BeforeEach
    void prepararBase() {
        EditalRepositorioMemoria.getInstancia().limpar();
        servico = new CadastroEditalServico();
    }

    @Test
    @DisplayName("CT-008 V1 - Cadastrar edital com início da submissão em 14/02/2027")
    void ct008V1DeveCadastrarQuandoInicioSubmissaoForAnteriorAoFim() {
        assertCadastroComInicioSubmissao(LocalDate.of(2027, 2, 14));
    }

    @Test
    @DisplayName("CT-008 V2 - Cadastrar edital com início da submissão igual ao fim")
    void ct008V2DeveCadastrarQuandoInicioSubmissaoForIgualAoFim() {
        assertCadastroComInicioSubmissao(LocalDate.of(2027, 2, 15));
    }

    @Test
    @DisplayName("CT-008 V3 - Recusar intervalo invertido de submissão")
    void ct008V3DeveRecusarIntervaloInvertidoDeSubmissao() {
        // Arrange
        LocalDate inicio = LocalDate.of(2027, 2, 16);

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> cadastrarBase("Extensão", 10, 2027, inicio, DadosDeTeste.FIM_SUBMISSAO,
                        DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));

        // Assert
        assertTrue(erro.getMessage().contains("submissão"));
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-009 V1 - Cadastrar edital com início da avaliação em 24/02/2027")
    void ct009V1DeveCadastrarQuandoInicioAvaliacaoForAnteriorAoFim() {
        assertCadastroComInicioAvaliacao(LocalDate.of(2027, 2, 24));
    }

    @Test
    @DisplayName("CT-009 V2 - Cadastrar edital com início da avaliação igual ao fim")
    void ct009V2DeveCadastrarQuandoInicioAvaliacaoForIgualAoFim() {
        assertCadastroComInicioAvaliacao(LocalDate.of(2027, 2, 25));
    }

    @Test
    @DisplayName("CT-009 V3 - Recusar intervalo invertido de avaliação")
    void ct009V3DeveRecusarIntervaloInvertidoDeAvaliacao() {
        // Arrange
        LocalDate inicio = LocalDate.of(2027, 2, 26);

        // Act
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> cadastrarBase("Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                        inicio, DadosDeTeste.FIM_AVALIACAO));

        // Assert
        assertTrue(erro.getMessage().contains("avaliação"));
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-010 V1 - Recusar edital sem título")
    void ct010V1DeveRecusarTituloAusente() {
        assertCampoObrigatorio(() -> cadastrarBase(
                "  ", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));
    }

    @Test
    @DisplayName("CT-010 V2 - Recusar edital sem início da submissão")
    void ct010V2DeveRecusarInicioSubmissaoAusente() {
        assertCampoObrigatorio(() -> cadastrarBase(
                "Extensão", 10, 2027, null, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));
    }

    @Test
    @DisplayName("CT-010 V3 - Recusar edital sem fim da submissão")
    void ct010V3DeveRecusarFimSubmissaoAusente() {
        assertCampoObrigatorio(() -> cadastrarBase(
                "Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, null,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));
    }

    @Test
    @DisplayName("CT-010 V4 - Recusar edital sem início da avaliação")
    void ct010V4DeveRecusarInicioAvaliacaoAusente() {
        assertCampoObrigatorio(() -> cadastrarBase(
                "Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                null, DadosDeTeste.FIM_AVALIACAO));
    }

    @Test
    @DisplayName("CT-010 V5 - Recusar edital sem fim da avaliação")
    void ct010V5DeveRecusarFimAvaliacaoAusente() {
        assertCampoObrigatorio(() -> cadastrarBase(
                "Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, null));
    }

    @Test
    @DisplayName("CT-011 V1 - Recusar número do edital igual a 0")
    void ct011V1DeveRecusarNumeroZero() {
        // Arrange
        int numero = 0;

        // Act
        assertThrows(IllegalArgumentException.class, () -> cadastrarBase(
                "Extensão", numero, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));

        // Assert
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-011 V2 - Aceitar número do edital igual a 1")
    void ct011V2DeveAceitarNumeroUm() {
        assertNumeroAceito(1);
    }

    @Test
    @DisplayName("CT-011 V3 - Aceitar número do edital igual a 2")
    void ct011V3DeveAceitarNumeroDois() {
        assertNumeroAceito(2);
    }

    @Test
    @DisplayName("CT-012 V1 - Recusar ano do edital igual a 0")
    void ct012V1DeveRecusarAnoZero() {
        // Arrange
        int ano = 0;

        // Act
        assertThrows(IllegalArgumentException.class, () -> cadastrarBase(
                "Extensão", 10, ano, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO));

        // Assert
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-012 V2 - Aceitar ano do edital igual a 1")
    void ct012V2DeveAceitarAnoUm() {
        assertAnoAceito(1);
    }

    @Test
    @DisplayName("CT-012 V3 - Aceitar ano do edital igual a 2")
    void ct012V3DeveAceitarAnoDois() {
        assertAnoAceito(2);
    }

    @Test
    @DisplayName("CT-013 - Atualizar edital preservando o identificador")
    void ct013DeveAtualizarEditalPreservandoId() {
        // Arrange
        Edital original = cadastrarEditalBase();
        LocalDate novoFimAvaliacao = LocalDate.of(2027, 2, 26);

        // Act
        Edital atualizado = servico.editar(
                original.getId(),
                original.getTitulo(),
                original.getNumero(),
                original.getAno(),
                original.getDataInicioSubmissao(),
                original.getDataFimSubmissao(),
                original.getDataInicioAvaliacao(),
                novoFimAvaliacao);

        // Assert
        assertEquals(original.getId(), atualizado.getId());
        assertEquals(novoFimAvaliacao, atualizado.getDataFimAvaliacao());
        assertEquals(original.getTitulo(), atualizado.getTitulo());
        assertEquals(original.getNumero(), atualizado.getNumero());
        assertEquals(original.getAno(), atualizado.getAno());
        assertEquals(1, servico.listarTodos().size());
    }

    @Test
    @DisplayName("CT-014 - Preservar edital após tentativa de edição inválida")
    void ct014DevePreservarEditalAposEdicaoInvalida() {
        // Arrange
        Edital original = cadastrarEditalBase();

        // Act
        assertThrows(IllegalArgumentException.class, () -> servico.editar(
                original.getId(),
                original.getTitulo(),
                original.getNumero(),
                original.getAno(),
                original.getDataInicioSubmissao(),
                original.getDataFimSubmissao(),
                original.getDataInicioAvaliacao(),
                LocalDate.of(2027, 2, 19)));

        // Assert
        Edital persistido = servico.listarTodos().get(0);
        assertEquals(original.getId(), persistido.getId());
        assertEquals(DadosDeTeste.FIM_AVALIACAO, persistido.getDataFimAvaliacao());
        assertEquals(1, servico.listarTodos().size());
    }

    @Test
    @DisplayName("CT-015 V1 - Listar editais quando a base estiver vazia")
    void ct015V1DeveRetornarListaVazia() {
        // Arrange
        // base restaurada no BeforeEach

        // Act
        List<Edital> editais = servico.listarTodos();

        // Assert
        assertTrue(editais.isEmpty());
    }

    @Test
    @DisplayName("CT-015 V2 - Listar exatamente os dois editais cadastrados")
    void ct015V2DeveListarOsDoisEditaisUmaVezCada() {
        // Arrange
        Edital extensao = cadastrarEditalBase();
        Edital pesquisa = cadastrarBase(
                "Pesquisa", 11, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);

        // Act
        List<Edital> editais = servico.listarTodos();

        // Assert
        assertEquals(2, editais.size());
        assertEquals(1, editais.stream().filter(item -> item.getId().equals(extensao.getId())).count());
        assertEquals(1, editais.stream().filter(item -> item.getId().equals(pesquisa.getId())).count());
    }

    private void assertCadastroComInicioSubmissao(LocalDate inicio) {
        // Arrange
        // dados da base da Wiki

        // Act
        Edital edital = cadastrarBase(
                "Extensão", 10, 2027, inicio, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);

        // Assert
        assertEquals(1, servico.listarTodos().size());
        assertEquals(inicio, edital.getDataInicioSubmissao());
        assertEquals(DadosDeTeste.FIM_SUBMISSAO, edital.getDataFimSubmissao());
    }

    private void assertCadastroComInicioAvaliacao(LocalDate inicio) {
        // Arrange
        // dados da base da Wiki

        // Act
        Edital edital = cadastrarBase(
                "Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                inicio, DadosDeTeste.FIM_AVALIACAO);

        // Assert
        assertEquals(1, servico.listarTodos().size());
        assertEquals(inicio, edital.getDataInicioAvaliacao());
        assertEquals(DadosDeTeste.FIM_AVALIACAO, edital.getDataFimAvaliacao());
    }

    private void assertCampoObrigatorio(Runnable acao) {
        // Arrange já preparado pelo chamador

        // Act
        assertThrows(IllegalArgumentException.class, acao::run);

        // Assert
        assertTrue(servico.listarTodos().isEmpty());
    }

    private void assertNumeroAceito(int numero) {
        // Arrange
        // demais campos da base

        // Act
        Edital edital = cadastrarBase(
                "Extensão", numero, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);

        // Assert
        assertEquals(numero, edital.getNumero());
        assertEquals(1, servico.listarTodos().size());
    }

    private void assertAnoAceito(int ano) {
        // Arrange
        // demais campos da base

        // Act
        Edital edital = cadastrarBase(
                "Extensão", 10, ano, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);

        // Assert
        assertEquals(ano, edital.getAno());
        assertEquals(1, servico.listarTodos().size());
    }

    private Edital cadastrarEditalBase() {
        return cadastrarBase(
                "Extensão", 10, 2027, DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);
    }

    private Edital cadastrarBase(
            String titulo,
            int numero,
            int ano,
            LocalDate inicioSub,
            LocalDate fimSub,
            LocalDate inicioAva,
            LocalDate fimAva) {
        return servico.cadastrar(titulo, numero, ano, inicioSub, fimSub, inicioAva, fimAva);
    }
}
