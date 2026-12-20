package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.FuncaoMembro;
import br.edu.ifpe.dominio.Membro;
import br.edu.ifpe.dominio.PlanoTrabalho;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.excecao.ProjetoNaoEditavelException;
import br.edu.ifpe.repositorio.ProjetoRepositorio;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;
import br.edu.ifpe.util.CpfUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class GerenciamentoMembrosServico {

    public static final int LIMITE_PLANOS = 4;

    private final ProjetoRepositorio projetoRepositorio;
    private final AtomicLong sequenciaMembros = new AtomicLong(1);
    private final AtomicLong sequenciaPlanos = new AtomicLong(1);

    public GerenciamentoMembrosServico() {
        this(ProjetoRepositorioMemoria.getInstancia());
    }

    public GerenciamentoMembrosServico(ProjetoRepositorio projetoRepositorio) {
        this.projetoRepositorio = projetoRepositorio;
    }

    public Projeto adicionarMembro(
            Long projetoId,
            String nome,
            String cpf,
            FuncaoMembro funcao,
            int cargaHoraria) {
        Projeto projeto = buscarEditavel(projetoId);
        String cpfNormalizado = CpfUtil.normalizar(cpf);
        boolean jaVinculado = projeto.getMembros().stream()
                .anyMatch(membro -> CpfUtil.normalizar(membro.getCpf()).equals(cpfNormalizado));
        if (jaVinculado) {
            throw new IllegalArgumentException("Participante já vinculado ao projeto.");
        }

        List<Membro> membros = new ArrayList<>(projeto.getMembros());
        membros.add(new Membro(sequenciaMembros.getAndIncrement(), nome, cpfNormalizado, funcao, cargaHoraria));
        return projetoRepositorio.atualizar(projeto.comMembros(membros));
    }

    public Projeto removerMembro(Long projetoId, String cpf) {
        Projeto projeto = buscarEditavel(projetoId);
        String cpfNormalizado = CpfUtil.normalizar(cpf);
        Membro membro = projeto.getMembros().stream()
                .filter(item -> CpfUtil.normalizar(item.getCpf()).equals(cpfNormalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Participante não encontrado."));

        List<Membro> membros = projeto.getMembros().stream()
                .filter(item -> !item.getId().equals(membro.getId()))
                .toList();
        List<PlanoTrabalho> planos = projeto.getPlanos().stream()
                .filter(plano -> !plano.getMembroId().equals(membro.getId()))
                .toList();
        return projetoRepositorio.atualizar(projeto.comMembros(membros).comPlanos(planos));
    }

    public Projeto adicionarPlano(Long projetoId, String cpfMembro, String nomeArquivo, byte[] conteudo) {
        Projeto projeto = buscarEditavel(projetoId);
        if (projeto.getPlanos().size() >= LIMITE_PLANOS) {
            throw new IllegalArgumentException("O projeto já atingiu o limite de 4 planos de trabalho.");
        }

        String cpfNormalizado = CpfUtil.normalizar(cpfMembro);
        Membro membro = projeto.getMembros().stream()
                .filter(item -> CpfUtil.normalizar(item.getCpf()).equals(cpfNormalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Participante não encontrado."));

        if (membro.getFuncao() != FuncaoMembro.BOLSISTA && membro.getFuncao() != FuncaoMembro.VOLUNTARIO) {
            throw new IllegalArgumentException("Planos de trabalho são permitidos apenas para bolsistas e voluntários.");
        }

        boolean jaPossuiPlano = projeto.getPlanos().stream()
                .anyMatch(plano -> plano.getMembroId().equals(membro.getId()));
        if (jaPossuiPlano) {
            throw new IllegalArgumentException("O participante já possui plano de trabalho.");
        }

        List<PlanoTrabalho> planos = new ArrayList<>(projeto.getPlanos());
        planos.add(new PlanoTrabalho(
                sequenciaPlanos.getAndIncrement(),
                nomeArquivo,
                conteudo,
                membro.getId(),
                membro.getFuncao()));
        return projetoRepositorio.atualizar(projeto.comPlanos(planos));
    }

    public PlanoTrabalho consultarPlano(Long projetoId, Long planoId) {
        return projetoRepositorio.buscarPorId(projetoId)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado."))
                .getPlanos().stream()
                .filter(plano -> plano.getId().equals(planoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Plano não encontrado."));
    }

    public void limparSequencias() {
        sequenciaMembros.set(1);
        sequenciaPlanos.set(1);
    }

    private Projeto buscarEditavel(Long projetoId) {
        Projeto projeto = projetoRepositorio.buscarPorId(projetoId)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado."));
        if (!projeto.isEditavel()) {
            throw new ProjetoNaoEditavelException();
        }
        return projeto;
    }
}
