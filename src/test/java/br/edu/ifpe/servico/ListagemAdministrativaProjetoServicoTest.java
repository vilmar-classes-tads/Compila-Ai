package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosProjeto;
import br.edu.ifpe.dominio.Edital;
import br.edu.ifpe.dominio.FiltrosProjeto;
import br.edu.ifpe.dominio.Ods;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ListagemAdministrativaProjetoServicoTest {

    @BeforeEach
    void limparRepositorio() {
        ProjetoRepositorioMemoria.limpar();
    }

    private DadosProjeto dados(String titulo, String campus, String edital) {
        return new DadosProjeto(titulo, "Resumo", List.of("java"),
                "Estudantes", "Tecnologia", campus, Set.of(Ods.ODS_4), true, edital);
    }

    private DadosProjeto dados(String titulo, String campus) {
        return dados(titulo, campus, "Edital 2026");
    }

    private Usuario usuario(Long id, String nome, Perfil perfil, String campus) {
        return new Usuario(id, nome, "123.456.789-00", "a@ifpe.edu.br", "hash",
                campus, "TI", "Mestre", null, null, null, null, Set.of(perfil));
    }

    @Test
    void adminGeralVeTodosOsProjetos() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife"));
        submissao.submeter(dados("Projeto B", "Caruaru"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario admin = usuario(1L, "Admin", Perfil.ADMIN_GERAL, null);

        assertEquals(2, servico.listar(admin, null).size());
    }

    @Test
    void gestorVeApenasProjetosDoProprioCampus() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife"));
        submissao.submeter(dados("Projeto B", "Caruaru"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario gestor = usuario(2L, "Gestor", Perfil.GESTOR, "Recife");

        List<Projeto> projetos = servico.listar(gestor, null);

        assertEquals(1, projetos.size());
        assertEquals("Recife", projetos.get(0).getCampus());
    }

    @Test
    void adminGeralFiltraPorCampus() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife"));
        submissao.submeter(dados("Projeto B", "Caruaru"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario admin = usuario(1L, "Admin", Perfil.ADMIN_GERAL, null);
        FiltrosProjeto filtros = new FiltrosProjeto(null, "Recife", null, null);

        assertEquals(1, servico.listar(admin, filtros).size());
    }

    @Test
    void adminGeralFiltraPorAreaTematica() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario admin = usuario(1L, "Admin", Perfil.ADMIN_GERAL, null);
        FiltrosProjeto filtros = new FiltrosProjeto(null, null, "Tecnologia", null);

        assertEquals(1, servico.listar(admin, filtros).size());
    }

    @Test
    void adminGeralFiltraPorStatus() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario admin = usuario(1L, "Admin", Perfil.ADMIN_GERAL, null);
        FiltrosProjeto filtros = new FiltrosProjeto(null, null, null, StatusProjeto.SUBMETIDO);

        assertEquals(1, servico.listar(admin, filtros).size());
    }

    @Test
    void adminGeralFiltraPorEdital() {
        SubmissaoProjetoServico submissao = new SubmissaoProjetoServico();
        submissao.submeter(dados("Projeto A", "Recife", "Edital 2026"));
        submissao.submeter(dados("Projeto B", "Recife", "Edital 2027"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario admin = usuario(1L, "Admin", Perfil.ADMIN_GERAL, null);
        FiltrosProjeto filtros = new FiltrosProjeto("Edital 2026", null, null, null);

        List<Projeto> projetos = servico.listar(admin, filtros);

        assertEquals(1, projetos.size());
        assertEquals("Edital 2026", projetos.get(0).getEdital());
    }

    @Test
    void usuarioComumNaoPodeListar() {
        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario comum = usuario(3L, "Comum", Perfil.AVALIADOR, "Recife");

        assertThrows(IllegalStateException.class, () -> servico.listar(comum, null));
    }

    @Test
    void diretorVeApenasStatusDaSuaEtapa() {
        ProjetoRepositorioMemoria.criarComId(new Projeto(
                1L, "Projeto A", "Resumo", List.of("java"), "Estudantes",
                "Tecnologia", "Recife", Set.of(Ods.ODS_4), true, StatusProjeto.APROVADO, "Edital 2026"));
        ProjetoRepositorioMemoria.criarComId(new Projeto(
                2L, "Projeto B", "Resumo", List.of("java"), "Estudantes",
                "Tecnologia", "Recife", Set.of(Ods.ODS_4), true, StatusProjeto.SUBMETIDO, "Edital 2026"));

        ListagemAdministrativaProjetoServico servico = new ListagemAdministrativaProjetoServico();
        Usuario diretor = usuario(4L, "Diretor", Perfil.DIRETOR, "Recife");

        List<Projeto> projetos = servico.listar(diretor, null);

        assertEquals(1, projetos.size());
        assertEquals(StatusProjeto.APROVADO, projetos.get(0).getStatus());
    }
}
