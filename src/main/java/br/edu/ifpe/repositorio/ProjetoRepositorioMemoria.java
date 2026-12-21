package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Anexo;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.StatusProjeto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public final class ProjetoRepositorioMemoria implements ProjetoRepositorio {

    private static final ProjetoRepositorioMemoria INSTANCIA = new ProjetoRepositorioMemoria();

    private final List<Projeto> projetos = new ArrayList<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public ProjetoRepositorioMemoria() {
    }

    public static ProjetoRepositorioMemoria getInstancia() {
        return INSTANCIA;
    }

    @Override
    public Projeto criarComId(Projeto projetoSemId) {
        Long id = sequencia.getAndIncrement();
        Projeto projeto = projetoSemId.comId(id);
        projetos.add(projeto);
        return projeto;
    }

    @Override
    public Projeto atualizar(Projeto projetoAtualizado) {
        for (int i = 0; i < projetos.size(); i++) {
            if (projetos.get(i).getId().equals(projetoAtualizado.getId())) {
                projetos.set(i, projetoAtualizado);
                return projetoAtualizado;
            }
        }
        throw new IllegalArgumentException("Projeto não encontrado para atualização.");
    }

    @Override
    public Optional<Projeto> buscarPorId(Long id) {
        return projetos.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    @Override
    public List<Projeto> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(projetos));
    }

    @Override
    public List<Projeto> buscarComFiltros(Long editalId, String campus, String area, StatusProjeto status) {
        return projetos.stream()
                .filter(p -> editalId == null || editalId.equals(p.getEditalId()))
                .filter(p -> campus == null || campus.isBlank() || p.getCampus().equalsIgnoreCase(campus))
                .filter(p -> area == null || area.isBlank() || p.getAreaTematica().equalsIgnoreCase(area))
                .filter(p -> status == null || p.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public Projeto adicionarAnexo(Long projetoId, Anexo anexo) {
        Projeto projeto = buscarPorId(projetoId)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado."));
        List<Anexo> novosAnexos = new ArrayList<>(projeto.getAnexos());
        novosAnexos.add(anexo);
        return atualizar(projeto.comAnexos(novosAnexos));
    }

    @Override
    public void limpar() {
        projetos.clear();
        sequencia.set(1);
    }
}
