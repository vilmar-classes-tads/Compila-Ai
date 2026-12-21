package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.AnexoProjeto;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.repositorio.AnexoProjetoRepositorioMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DownloadArquivoProjetoServicoTest {

    @BeforeEach
    void limpar() {
        AnexoProjetoRepositorioMemoria.limpar();
    }

    private Usuario usuario(Long id, Perfil perfil, String campus) {
        return new Usuario(id, "Nome", "123.456.789-00", "a@ifpe.edu.br", "hash",
                campus, "TI", "Mestre", null, null, null, null, Set.of(perfil));
    }

    @Test
    void adminGeralBaixaAnexoMesmoSemSerDono() {
        AnexoProjeto anexo = AnexoProjetoRepositorioMemoria.criar("plano.pdf", "/tmp/plano.pdf", 99L);
        DownloadArquivoProjetoServico servico = new DownloadArquivoProjetoServico();
        Usuario admin = usuario(1L, Perfil.ADMIN_GERAL, null);

        AnexoProjeto baixado = servico.baixar(admin, anexo.getId());

        assertEquals("plano.pdf", baixado.getNomeArquivo());
    }

    @Test
    void gestorBaixaAnexoDoProprioCampus() {
        AnexoProjeto anexo = AnexoProjetoRepositorioMemoria.criar("plano.pdf", "/tmp/plano.pdf", 99L);
        DownloadArquivoProjetoServico servico = new DownloadArquivoProjetoServico();
        Usuario gestor = usuario(2L, Perfil.GESTOR, "Recife");

        assertNotNull(servico.baixar(gestor, anexo.getId()));
    }

    @Test
    void usuarioComumNaoPodeBaixar() {
        AnexoProjeto anexo = AnexoProjetoRepositorioMemoria.criar("plano.pdf", "/tmp/plano.pdf", 99L);
        DownloadArquivoProjetoServico servico = new DownloadArquivoProjetoServico();
        Usuario comum = usuario(3L, Perfil.AVALIADOR, "Recife");

        assertThrows(IllegalStateException.class, () -> servico.baixar(comum, anexo.getId()));
    }
}
