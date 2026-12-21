package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.Anexo;
import br.edu.ifpe.dominio.ArquivoBaixado;
import br.edu.ifpe.dominio.Edital;
import br.edu.ifpe.dominio.FuncaoMembro;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.repositorio.EditalRepositorioMemoria;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;
import br.edu.ifpe.suporte.DadosDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Issue #5 - Listagem administrativa")
class ListagemProjetosServicoTest {

    private static final byte[] CONTEUDO_ANEXO = "conteudo-anexo".getBytes(StandardCharsets.UTF_8);
    private static final byte[] CONTEUDO_PLANO = "conteudo-plano".getBytes(StandardCharsets.UTF_8);

    private SubmissaoProjetoServico servico;
    private GerenciamentoMembrosServico membrosServico;
    private Usuario admin;
    private Long editalE1;
    private Long editalE2;
    private Projeto projetoA;
    private Projeto projetoB;
    private Projeto projetoC;
    private Projeto projetoD;

    @BeforeEach
    void prepararBase() {
        ProjetoRepositorioMemoria.getInstancia().limpar();
        EditalRepositorioMemoria.getInstancia().limpar();
        servico = new SubmissaoProjetoServico();
        membrosServico = new GerenciamentoMembrosServico();
        membrosServico.limparSequencias();
        admin = DadosDeTeste.adminGeral();

        CadastroEditalServico editalServico = new CadastroEditalServico();
        Edital e1 = editalServico.cadastrar(
                "Extensão", 10, 2027,
                DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);
        Edital e2 = editalServico.cadastrar(
                "Pesquisa", 11, 2027,
                DadosDeTeste.INICIO_SUBMISSAO, DadosDeTeste.FIM_SUBMISSAO,
                DadosDeTeste.INICIO_AVALIACAO, DadosDeTeste.FIM_AVALIACAO);
        editalE1 = e1.getId();
        editalE2 = e2.getId();

        // A = Recife, E1, Educação, S. B = Olinda, E1, Educação, S.
        // C = Recife, E2, Saúde, T. D = Recife, E2, Saúde, S.
        projetoA = salvar("Recife", "Educação", StatusProjeto.SUBMETIDO, editalE1);
        projetoB = salvar("Olinda", "Educação", StatusProjeto.SUBMETIDO, editalE1);
        projetoC = salvar("Recife", "Saúde", StatusProjeto.RASCUNHO, editalE2);
        projetoD = salvar("Recife", "Saúde", StatusProjeto.SUBMETIDO, editalE2);
    }

    @Test
    @DisplayName("CT-032 - Listar todos os projetos como Administrador Geral")
    void ct032DeveListarTodosOsProjetosComoAdmin() {
        // Arrange
        // projetos A, B, C e D preparados no BeforeEach

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, null, null, null, null);

        // Assert
        assertEquals(Set.of(projetoA.getId(), projetoB.getId(), projetoC.getId(), projetoD.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-033 - Filtrar projetos por edital")
    void ct033DeveFiltrarPorEdital() {
        // Arrange
        // filtro E1

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, editalE1, null, null, null);

        // Assert
        assertEquals(Set.of(projetoA.getId(), projetoB.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-034 - Filtrar projetos por campus")
    void ct034DeveFiltrarPorCampus() {
        // Arrange
        // campus Recife

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, null, "Recife", null, null);

        // Assert
        assertEquals(Set.of(projetoA.getId(), projetoC.getId(), projetoD.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-035 - Filtrar projetos por área")
    void ct035DeveFiltrarPorArea() {
        // Arrange
        // área Saúde

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, null, null, "Saúde", null);

        // Assert
        assertEquals(Set.of(projetoC.getId(), projetoD.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-036 - Filtrar projetos por status")
    void ct036DeveFiltrarPorStatus() {
        // Arrange
        StatusProjeto statusPermitido = DadosDeTeste.statusPermitido();

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, null, null, null, statusPermitido);

        // Assert
        assertEquals(Set.of(projetoA.getId(), projetoB.getId(), projetoD.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-037 V1 - Combinar campus Recife e edital E1")
    void ct037V1DeveCombinarCampusEEdital() {
        // Arrange
        // interseção Recife + E1

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, editalE1, "Recife", null, null);

        // Assert
        assertEquals(Set.of(projetoA.getId()), ids(resultado));
    }

    @Test
    @DisplayName("CT-037 V2 - Combinar campus Olinda e área Saúde sem resultados")
    void ct037V2DeveRetornarListaVaziaNaIntersecaoSemResultado() {
        // Arrange
        // Olinda + Saúde

        // Act
        List<Projeto> resultado = servico.listarProjetos(admin, null, "Olinda", "Saúde", null);

        // Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("CT-038 V1 - Gestor de Recife consulta por campus e etapa")
    void ct038V1GestorDeveVerSomenteCampusEEtapaPermitidos() {
        assertConsultaLocal(DadosDeTeste.gestorRecife());
    }

    @Test
    @DisplayName("CT-038 V2 - Diretor de Recife consulta por campus e etapa")
    void ct038V2DiretorDeveVerSomenteCampusEEtapaPermitidos() {
        assertConsultaLocal(DadosDeTeste.diretorRecife());
    }

    @Test
    @DisplayName("CT-039 V1 - Administrador Geral baixa anexo de outro autor")
    void ct039V1AdminDeveBaixarAnexoDeOutroAutor() {
        assertDownloadAnexo(admin);
    }

    @Test
    @DisplayName("CT-039 V2 - Gestor de Recife baixa anexo de outro autor")
    void ct039V2GestorDeveBaixarAnexoDeOutroAutor() {
        assertDownloadAnexo(DadosDeTeste.gestorRecife());
    }

    @Test
    @DisplayName("CT-039 V3 - Diretor de Recife baixa anexo de outro autor")
    void ct039V3DiretorDeveBaixarAnexoDeOutroAutor() {
        assertDownloadAnexo(DadosDeTeste.diretorRecife());
    }

    @Test
    @DisplayName("CT-040 V1 - Administrador Geral baixa plano de outro autor")
    void ct040V1AdminDeveBaixarPlanoDeOutroAutor() {
        assertDownloadPlano(admin);
    }

    @Test
    @DisplayName("CT-040 V2 - Gestor de Recife baixa plano de outro autor")
    void ct040V2GestorDeveBaixarPlanoDeOutroAutor() {
        assertDownloadPlano(DadosDeTeste.gestorRecife());
    }

    @Test
    @DisplayName("CT-040 V3 - Diretor de Recife baixa plano de outro autor")
    void ct040V3DiretorDeveBaixarPlanoDeOutroAutor() {
        assertDownloadPlano(DadosDeTeste.diretorRecife());
    }

    private void assertConsultaLocal(Usuario usuarioLocal) {
        // Arrange
        // projetos da base e perfil local de Recife

        // Act
        List<Projeto> resultado = servico.listarProjetos(usuarioLocal, null, null, null, null);

        // Assert
        assertEquals(Set.of(projetoA.getId(), projetoD.getId()), ids(resultado));
    }

    private void assertDownloadAnexo(Usuario usuario) {
        // Arrange
        Anexo anexo = new Anexo(1L, "anexo.pdf", CONTEUDO_ANEXO);
        servico.adicionarAnexo(projetoA.getId(), anexo);

        // Act
        ArquivoBaixado baixado = servico.baixarAnexo(usuario, projetoA.getId(), 1L);

        // Assert
        assertEquals("anexo.pdf", baixado.nomeArquivo());
        assertArrayEquals(CONTEUDO_ANEXO, baixado.conteudo());
    }

    private void assertDownloadPlano(Usuario usuario) {
        // Arrange
        Projeto rascunhoA = projetoA;
        // o plano da Wiki fica no projeto A; como A já está submetido, preparo o plano
        // em um rascunho equivalente e, para o download administrativo, vinculo o arquivo
        // diretamente no projeto A visível à listagem.
        membrosServico.adicionarMembro(
                projetoC.getId(), "Ana Lima", DadosDeTeste.CPF_ANA, FuncaoMembro.VOLUNTARIO, 10);
        Projeto comPlanoRascunho = membrosServico.adicionarPlano(
                projetoC.getId(), DadosDeTeste.CPF_ANA, "plano.pdf", CONTEUDO_PLANO);
        PlanoTrabalho planoRascunho = comPlanoRascunho.getPlanos().get(0);

        Projeto projetoAComPlano = servico.visualizar(rascunhoA.getId())
                .comPlanos(List.of(new PlanoTrabalho(
                        planoRascunho.getId(),
                        "plano.pdf",
                        CONTEUDO_PLANO,
                        planoRascunho.getMembroId(),
                        FuncaoMembro.VOLUNTARIO)));
        ProjetoRepositorioMemoria.getInstancia().atualizar(projetoAComPlano);

        // Act
        ArquivoBaixado baixado = servico.baixarPlano(usuario, projetoA.getId(), planoRascunho.getId());

        // Assert
        assertEquals("plano.pdf", baixado.nomeArquivo());
        assertArrayEquals(CONTEUDO_PLANO, baixado.conteudo());
    }

    private Projeto salvar(String campus, String area, StatusProjeto status, Long editalId) {
        if (status == StatusProjeto.RASCUNHO) {
            return servico.salvarRascunho(DadosDeTeste.propostaListagem(campus, area, false, editalId));
        }
        return servico.submeter(DadosDeTeste.propostaListagem(campus, area, true, editalId));
    }

    private Set<Long> ids(List<Projeto> projetos) {
        return projetos.stream().map(Projeto::getId).collect(Collectors.toSet());
    }
}
