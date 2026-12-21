package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.*;
import br.edu.ifpe.dominio.excecao.ProjetoNaoEditavelException;
import br.edu.ifpe.repositorio.ProjetoRepositorio;
import br.edu.ifpe.repositorio.ProjetoRepositorioMemoria;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class SubmissaoProjetoServico {

    private static final Set<StatusProjeto> ETAPAS_PERMITIDAS_CAMPUS =
            EnumSet.of(StatusProjeto.SUBMETIDO, StatusProjeto.CORRECAO);

    private final ProjetoRepositorio projetoRepositorio;

    public SubmissaoProjetoServico() {
        this(ProjetoRepositorioMemoria.getInstancia());
    }

    public SubmissaoProjetoServico(ProjetoRepositorio projetoRepositorio) {
        this.projetoRepositorio = projetoRepositorio;
    }

    public Projeto salvarRascunho(DadosProjeto dados) {
        validarDadosBasicos(dados);
        return projetoRepositorio.criarComId(montar(null, dados, StatusProjeto.RASCUNHO, null));
    }

    public Projeto submeter(DadosProjeto dados) {
        validarDadosBasicos(dados);
        validarSubmissao(dados);
        return projetoRepositorio.criarComId(montar(null, dados, StatusProjeto.SUBMETIDO, null));
    }

    public Projeto submeterExistente(Long id, DadosProjeto dados) {
        Projeto existente = visualizar(id);
        if (existente.getStatus() == StatusProjeto.SUBMETIDO) {
            throw new IllegalArgumentException("Projeto já submetido. Reenvio não permitido.");
        }
        garantirEditavel(existente);
        validarDadosBasicos(dados);
        validarSubmissao(dados);
        return projetoRepositorio.atualizar(montar(
                id, dados, StatusProjeto.SUBMETIDO, existente));
    }

    public Projeto editar(Long id, DadosProjeto dados) {
        Projeto existente = visualizar(id);
        garantirEditavel(existente);
        validarDadosBasicos(dados);
        return projetoRepositorio.atualizar(montar(
                id, dados, existente.getStatus(), existente));
    }

    public Projeto visualizar(Long id) {
        return projetoRepositorio.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado."));
    }

    public List<Projeto> listarProjetos(
            Usuario usuarioLogado,
            Long editalId,
            String campus,
            String area,
            StatusProjeto status) {
        if (usuarioLogado.getPerfis().contains(Perfil.ADMIN_GERAL)) {
            return projetoRepositorio.buscarComFiltros(editalId, campus, area, status);
        }
        if (ehPerfilLocal(usuarioLogado)) {
            List<Projeto> doCampus = projetoRepositorio.buscarComFiltros(
                    editalId, usuarioLogado.getCampus(), area, status);
            return doCampus.stream()
                    .filter(projeto -> ETAPAS_PERMITIDAS_CAMPUS.contains(projeto.getStatus()))
                    .toList();
        }
        throw new IllegalArgumentException("Usuário sem permissão para listar projetos.");
    }

    public void adicionarAnexo(Long projetoId, Anexo anexo) {
        projetoRepositorio.adicionarAnexo(projetoId, anexo);
    }

    public byte[] baixarAnexo(Long projetoId, Long anexoId) {
        return baixarAnexo(null, projetoId, anexoId).conteudo();
    }

    public ArquivoBaixado baixarAnexo(Usuario usuarioLogado, Long projetoId, Long anexoId) {
        garantirDownloadAdministrativo(usuarioLogado);
        Projeto projeto = visualizar(projetoId);
        Anexo anexo = projeto.getAnexos().stream()
                .filter(a -> a.getId().equals(anexoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Anexo não encontrado."));
        return new ArquivoBaixado(anexo.getNomeArquivo(), anexo.getConteudo());
    }

    public ArquivoBaixado baixarPlano(Usuario usuarioLogado, Long projetoId, Long planoId) {
        garantirDownloadAdministrativo(usuarioLogado);
        Projeto projeto = visualizar(projetoId);
        PlanoTrabalho plano = projeto.getPlanos().stream()
                .filter(p -> p.getId().equals(planoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Plano não encontrado."));
        return new ArquivoBaixado(plano.getNomeArquivo(), plano.getConteudo());
    }

    private boolean ehPerfilLocal(Usuario usuarioLogado) {
        return usuarioLogado.getPerfis().contains(Perfil.GESTOR)
                || usuarioLogado.getPerfis().contains(Perfil.DIRETOR);
    }

    private void garantirDownloadAdministrativo(Usuario usuarioLogado) {
        if (usuarioLogado == null) {
            return;
        }
        if (usuarioLogado.getPerfis().contains(Perfil.ADMIN_GERAL) || ehPerfilLocal(usuarioLogado)) {
            return;
        }
        throw new IllegalArgumentException("Usuário sem permissão para baixar arquivos.");
    }

    private void garantirEditavel(Projeto projeto) {
        if (!projeto.isEditavel()) {
            throw new ProjetoNaoEditavelException();
        }
    }

    private void validarDadosBasicos(DadosProjeto dados) {
        if (isBlank(dados.titulo()) || isBlank(dados.resumo()) || dados.palavrasChave() == null
            || dados.palavrasChave().isEmpty() || isBlank(dados.publicoAlvo())
            || isBlank(dados.areaTematica()) || isBlank(dados.campus())) {
            throw new IllegalArgumentException("Preencha os dados básicos obrigatórios.");
        }
    }

    private void validarSubmissao(DadosProjeto dados) {
        if (dados.ods() == null || dados.ods().isEmpty()) throw new IllegalArgumentException("Selecione ao menos um ODS.");
        if (!dados.aceiteTermoCompromisso()) throw new IllegalArgumentException("É necessário aceitar o Termo.");
    }

    private Projeto montar(Long id, DadosProjeto dados, StatusProjeto status, Projeto existente) {
        Long editalId = dados.editalId() != null
                ? dados.editalId()
                : existente == null ? null : existente.getEditalId();
        return new Projeto(
                id, dados.titulo().trim(), dados.resumo().trim(), dados.palavrasChave(),
                dados.publicoAlvo().trim(), dados.areaTematica().trim(), dados.campus().trim(),
                dados.ods(), dados.aceiteTermoCompromisso(), status,
                existente == null ? null : existente.getAnexos(),
                editalId,
                existente == null ? null : existente.getMembros(),
                existente == null ? null : existente.getPlanos());
    }

    private boolean isBlank(String valor) { return valor == null || valor.isBlank(); }
}
