package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Edital;

import java.util.List;

public interface EditalRepositorio {

    Edital criarComId(Edital editalSemId);

    List<Edital> listarTodos();

    Edital atualizar(Edital editalAtualizado);

    void limpar();
}
