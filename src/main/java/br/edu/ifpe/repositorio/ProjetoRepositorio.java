package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Anexo;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;

import java.util.List;
import java.util.Optional;

public interface ProjetoRepositorio {

    Projeto criarComId(Projeto projetoSemId);

    Projeto atualizar(Projeto projetoAtualizado);

    Optional<Projeto> buscarPorId(Long id);

    List<Projeto> listarTodos();

    List<Projeto> buscarComFiltros(Long editalId, String campus, String area, StatusProjeto status);

    Projeto adicionarAnexo(Long projetoId, Anexo anexo);

    void limpar();
}
