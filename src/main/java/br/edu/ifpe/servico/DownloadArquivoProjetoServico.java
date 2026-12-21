package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.AnexoProjeto;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.repositorio.AnexoProjetoRepositorioMemoria;

import java.util.List;

public class DownloadArquivoProjetoServico {

    public AnexoProjeto baixar(Usuario usuario, Long anexoId) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário é obrigatório.");
        }
        if (anexoId == null) {
            throw new IllegalArgumentException("O ID do anexo é obrigatório.");
        }
        AnexoProjeto anexo = AnexoProjetoRepositorioMemoria.buscarPorId(anexoId)
                .orElseThrow(() -> new IllegalArgumentException("Anexo não encontrado."));
        if (!podeBaixar(usuario)) {
            throw new IllegalStateException("Usuário sem permissão para download.");
        }
        return anexo;
    }

    public List<AnexoProjeto> listarAnexosDoProjeto(Usuario usuario, Long projetoId) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário é obrigatório.");
        }
        if (!podeBaixar(usuario)) {
            throw new IllegalStateException("Usuário sem permissão para download.");
        }
        return AnexoProjetoRepositorioMemoria.listarPorProjeto(projetoId);
    }

    private boolean podeBaixar(Usuario usuario) {
        return usuario.getPerfis().contains(Perfil.ADMIN_GERAL)
                || usuario.getPerfis().contains(Perfil.GESTOR)
                || usuario.getPerfis().contains(Perfil.DIRETOR);
    }
}
