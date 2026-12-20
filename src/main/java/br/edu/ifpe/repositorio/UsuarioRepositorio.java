package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio {

    Usuario criarComId(Usuario usuarioSemId);

    Optional<Usuario> buscarPorCpf(String cpf);

    Optional<Usuario> buscarPorEmail(String email);

    List<Usuario> listarTodos();

    void limpar();
}
