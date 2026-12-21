package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.FiltrosProjeto;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ListagemAdministrativaProjetoServico {

    private static final Set<StatusProjeto> STATUS_GESTOR =
            Set.of(StatusProjeto.SUBMETIDO, StatusProjeto.EM_AVALIACAO);
    private static final Set<StatusProjeto> STATUS_DIRETOR =
            Set.of(StatusProjeto.EM_AVALIACAO, StatusProjeto.APROVADO,
                    StatusProjeto.REPROVADO);

    public List<Projeto> listar(Usuario usuario, FiltrosProjeto filtros) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário é obrigatório.");
        }
        if (usuario.getPerfis().contains(Perfil.ADMIN_GERAL)) {
            return aplicarFiltros(ProjetoRepositorioMemoria.listarTodos(), filtros);
        }
        if (usuario.getPerfis().contains(Perfil.GESTOR)) {
            return aplicarFiltros(
                    filtrarPorCampusEStatus(usuario, STATUS_GESTOR), filtros);
        }
        if (usuario.getPerfis().contains(Perfil.DIRETOR)) {
            return aplicarFiltros(
                    filtrarPorCampusEStatus(usuario, STATUS_DIRETOR), filtros);
        }
        throw new IllegalStateException("Usuário sem permissão para listagem administrativa.");
    }

    private List<Projeto> filtrarPorCampusEStatus(Usuario usuario, Set<StatusProjeto> statusPermitidos) {
        return ProjetoRepositorioMemoria.listarTodos().stream()
                .filter(p -> p.getCampus().equals(usuario.getCampus()))
                .filter(p -> statusPermitidos.contains(p.getStatus()))
                .collect(Collectors.toList());
    }

    private List<Projeto> aplicarFiltros(List<Projeto> projetos, FiltrosProjeto filtros) {
        if (filtros == null) {
            return projetos;
        }
        return projetos.stream()
                .filter(p -> filtros.edital() == null
                        || p.getEdital() != null && p.getEdital().equals(filtros.edital()))
                .filter(p -> filtros.campus() == null
                        || p.getCampus().equals(filtros.campus()))
                .filter(p -> filtros.areaTematica() == null
                        || p.getAreaTematica().equals(filtros.areaTematica()))
                .filter(p -> filtros.status() == null
                        || p.getStatus() == filtros.status())
                .collect(Collectors.toList());
    }
}
