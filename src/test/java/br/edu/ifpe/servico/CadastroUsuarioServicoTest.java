package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosCadastroUsuario;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Sexo;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.dominio.excecao.CpfJaCadastradoException;
import br.edu.ifpe.dominio.excecao.EmailJaCadastradoException;
import br.edu.ifpe.dominio.excecao.ValidacaoCadastroException;
import br.edu.ifpe.repositorio.UsuarioRepositorioMemoria;
import br.edu.ifpe.suporte.DadosDeTeste;
import br.edu.ifpe.util.SenhaUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Issue #1 - Cadastro de usuários")
class CadastroUsuarioServicoTest {

    private CadastroUsuarioServico servico;

    @BeforeEach
    void prepararBase() {
        UsuarioRepositorioMemoria.getInstancia().limpar();
        servico = new CadastroUsuarioServico();
    }

    @Test
    @DisplayName("CT-001 V1 - Recusar senha com 5 caracteres")
    void ct001V1DeveRecusarSenhaAbaixoDoMinimo() {
        // Arrange
        DadosCadastroUsuario dados = DadosDeTeste.cadastroAna("Abc12");

        // Act
        ValidacaoCadastroException erro = assertThrows(
                ValidacaoCadastroException.class,
                () -> servico.cadastrar(dados));

        // Assert
        assertTrue(erro.getMessage().contains("mínimo"));
        assertTrue(UsuarioRepositorioMemoria.getInstancia().listarTodos().isEmpty());
    }

    @Test
    @DisplayName("CT-001 V2 - Aceitar senha no limite mínimo de 6 caracteres")
    void ct001V2DeveAceitarSenhaNoLimiteMinimo() {
        // Arrange
        DadosCadastroUsuario dados = DadosDeTeste.cadastroAna("Abc123");

        // Act
        Usuario usuario = servico.cadastrar(dados);

        // Assert
        assertEquals(1, UsuarioRepositorioMemoria.getInstancia().listarTodos().size());
        assertEquals("Ana Lima", usuario.getNomeCompleto());
        assertNull(usuario.getNomeSocial());
        assertNull(usuario.getSexo());
        assertNull(usuario.getLinkLattes());
        assertNull(usuario.getTelefone());
    }

    @Test
    @DisplayName("CT-001 V3 - Aceitar senha com 7 caracteres")
    void ct001V3DeveAceitarSenhaAcimaDoMinimo() {
        // Arrange
        DadosCadastroUsuario dados = DadosDeTeste.cadastroAna("Abc1234");

        // Act
        Usuario usuario = servico.cadastrar(dados);

        // Assert
        assertEquals(1, UsuarioRepositorioMemoria.getInstancia().listarTodos().size());
        assertEquals(usuario.getId(), UsuarioRepositorioMemoria.getInstancia().listarTodos().get(0).getId());
    }

    @Test
    @DisplayName("CT-002 V1 - Impedir cadastro sem nome")
    void ct002V1DeveImpedirCadastroSemNome() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                null, DadosDeTeste.CPF_ANA, DadosDeTeste.EMAIL_ANA, DadosDeTeste.SENHA_ANA,
                "Recife", "Computação", "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V2 - Impedir cadastro sem CPF")
    void ct002V2DeveImpedirCadastroSemCpf() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", null, DadosDeTeste.EMAIL_ANA, DadosDeTeste.SENHA_ANA,
                "Recife", "Computação", "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V3 - Impedir cadastro sem e-mail")
    void ct002V3DeveImpedirCadastroSemEmail() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", DadosDeTeste.CPF_ANA, "  ", DadosDeTeste.SENHA_ANA,
                "Recife", "Computação", "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V4 - Impedir cadastro sem senha")
    void ct002V4DeveImpedirCadastroSemSenha() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", DadosDeTeste.CPF_ANA, DadosDeTeste.EMAIL_ANA, null,
                "Recife", "Computação", "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V5 - Impedir cadastro sem campus")
    void ct002V5DeveImpedirCadastroSemCampus() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", DadosDeTeste.CPF_ANA, DadosDeTeste.EMAIL_ANA, DadosDeTeste.SENHA_ANA,
                "", "Computação", "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V6 - Impedir cadastro sem área de formação")
    void ct002V6DeveImpedirCadastroSemArea() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", DadosDeTeste.CPF_ANA, DadosDeTeste.EMAIL_ANA, DadosDeTeste.SENHA_ANA,
                "Recife", null, "Mestre"));
    }

    @Test
    @DisplayName("CT-002 V7 - Impedir cadastro sem titulação")
    void ct002V7DeveImpedirCadastroSemTitulacao() {
        assertCadastroObrigatorioAusente(DadosDeTeste.cadastro(
                "Ana Lima", DadosDeTeste.CPF_ANA, DadosDeTeste.EMAIL_ANA, DadosDeTeste.SENHA_ANA,
                "Recife", "Computação", " "));
    }

    @Test
    @DisplayName("CT-003 - Impedir CPF duplicado, inclusive sem máscara")
    void ct003DeveImpedirCpfDuplicadoSemMascara() {
        // Arrange
        servico.cadastrar(DadosDeTeste.cadastroAna());
        DadosCadastroUsuario duplicado = DadosDeTeste.cadastro(
                "Bruno Souza",
                DadosDeTeste.CPF_ANA_SEM_MASCARA,
                "bruno.teste@ifpe.edu.br",
                DadosDeTeste.SENHA_ANA,
                "Olinda",
                "Computação",
                "Mestre");

        // Act
        CpfJaCadastradoException erro = assertThrows(
                CpfJaCadastradoException.class,
                () -> servico.cadastrar(duplicado));

        // Assert
        assertTrue(erro.getMessage().toLowerCase().contains("cpf"));
        assertEquals(1, UsuarioRepositorioMemoria.getInstancia().listarTodos().size());
        assertEquals("Ana Lima", UsuarioRepositorioMemoria.getInstancia().listarTodos().get(0).getNomeCompleto());
    }

    @Test
    @DisplayName("CT-004 - Impedir e-mail duplicado com diferença de caixa")
    void ct004DeveImpedirEmailDuplicadoComDiferencaDeCaixa() {
        // Arrange
        servico.cadastrar(DadosDeTeste.cadastroAna());
        DadosCadastroUsuario duplicado = DadosDeTeste.cadastro(
                "Bruno Souza",
                DadosDeTeste.CPF_BRUNO,
                "ANA.TESTE@IFPE.EDU.BR",
                DadosDeTeste.SENHA_ANA,
                "Olinda",
                "Computação",
                "Mestre");

        // Act
        EmailJaCadastradoException erro = assertThrows(
                EmailJaCadastradoException.class,
                () -> servico.cadastrar(duplicado));

        // Assert
        assertTrue(erro.getMessage().toLowerCase().contains("mail"));
        assertEquals(1, UsuarioRepositorioMemoria.getInstancia().listarTodos().size());
        assertEquals(DadosDeTeste.EMAIL_ANA, UsuarioRepositorioMemoria.getInstancia().listarTodos().get(0).getEmailInstitucional());
    }

    @Test
    @DisplayName("CT-005 - Persistir campos opcionais")
    void ct005DevePersistirCamposOpcionais() {
        // Arrange
        DadosCadastroUsuario dados = new DadosCadastroUsuario(
                "Ana Lima",
                DadosDeTeste.CPF_ANA,
                DadosDeTeste.EMAIL_ANA,
                DadosDeTeste.SENHA_ANA,
                "Recife",
                "Computação",
                "Mestre",
                "Ana",
                Sexo.OUTRO,
                "https://lattes.cnpq.br/1234567890123456",
                "(81) 99999-0000");

        // Act
        Usuario usuario = servico.cadastrar(dados);
        Usuario persistido = UsuarioRepositorioMemoria.getInstancia().buscarPorCpf(DadosDeTeste.CPF_ANA).orElseThrow();

        // Assert
        assertEquals("Ana", usuario.getNomeSocial());
        assertEquals(Sexo.OUTRO, persistido.getSexo());
        assertEquals("(81) 99999-0000", persistido.getTelefone());
        assertEquals("https://lattes.cnpq.br/1234567890123456", persistido.getLinkLattes());
    }

    @Test
    @DisplayName("CT-006 - Atribuir perfis padrão de coordenador e avaliador")
    void ct006DeveAtribuirPerfisPadrao() {
        // Arrange
        DadosCadastroUsuario dados = DadosDeTeste.cadastroAna();

        // Act
        Usuario usuario = servico.cadastrar(dados);

        // Assert
        assertEquals(2, usuario.getPerfis().size());
        assertTrue(usuario.getPerfis().contains(Perfil.COORDENADOR));
        assertTrue(usuario.getPerfis().contains(Perfil.AVALIADOR));
    }

    @Test
    @DisplayName("CT-007 - Armazenar senha em hash distinto do texto original")
    void ct007DeveArmazenarSenhaEmHash() {
        // Arrange
        DadosCadastroUsuario dados = DadosDeTeste.cadastroAna();

        // Act
        Usuario usuario = servico.cadastrar(dados);

        // Assert
        assertNotEquals(DadosDeTeste.SENHA_ANA, usuario.getSenhaHash());
        assertEquals(SenhaUtil.hash(DadosDeTeste.SENHA_ANA), usuario.getSenhaHash());
        assertNotEquals(SenhaUtil.hash("outraSenha"), usuario.getSenhaHash());
    }

    private void assertCadastroObrigatorioAusente(DadosCadastroUsuario dados) {
        // Arrange já recebido

        // Act
        ValidacaoCadastroException erro = assertThrows(
                ValidacaoCadastroException.class,
                () -> servico.cadastrar(dados));

        // Assert
        assertTrue(erro.getMessage().contains("obrigatórios"));
        assertTrue(UsuarioRepositorioMemoria.getInstancia().listarTodos().isEmpty());
    }
}
