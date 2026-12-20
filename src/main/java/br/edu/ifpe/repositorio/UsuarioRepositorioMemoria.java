package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.util.CpfUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class UsuarioRepositorioMemoria implements UsuarioRepositorio {

    private static final UsuarioRepositorioMemoria INSTANCIA = new UsuarioRepositorioMemoria();

    private final Map<String, Usuario> porCpf = new HashMap<>();
    private final Map<String, Usuario> porEmail = new HashMap<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public UsuarioRepositorioMemoria() {
    }

    public static UsuarioRepositorioMemoria getInstancia() {
        return INSTANCIA;
    }

    @Override
    public Usuario criarComId(Usuario usuarioSemId) {
        Long id = sequencia.getAndIncrement();
        Usuario usuario = new Usuario(
                id,
                usuarioSemId.getNomeCompleto(),
                usuarioSemId.getCpf(),
                usuarioSemId.getEmailInstitucional(),
                usuarioSemId.getSenhaHash(),
                usuarioSemId.getCampus(),
                usuarioSemId.getAreaFormacao(),
                usuarioSemId.getTitulacao(),
                usuarioSemId.getNomeSocial(),
                usuarioSemId.getSexo(),
                usuarioSemId.getLinkLattes(),
                usuarioSemId.getTelefone(),
                usuarioSemId.getPerfis());
        return salvar(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        return Optional.ofNullable(porCpf.get(CpfUtil.normalizar(cpf)));
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return Optional.ofNullable(porEmail.get(normalizarEmail(email)));
    }

    @Override
    public List<Usuario> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(porCpf.values()));
    }

    @Override
    public void limpar() {
        porCpf.clear();
        porEmail.clear();
        sequencia.set(1);
    }

    private Usuario salvar(Usuario usuario) {
        porCpf.put(CpfUtil.normalizar(usuario.getCpf()), usuario);
        porEmail.put(normalizarEmail(usuario.getEmailInstitucional()), usuario);
        return usuario;
    }

    private static String normalizarEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase();
    }
}
