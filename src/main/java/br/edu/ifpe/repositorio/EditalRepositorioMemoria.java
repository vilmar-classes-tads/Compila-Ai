package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.Edital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public final class EditalRepositorioMemoria implements EditalRepositorio {

    private static final EditalRepositorioMemoria INSTANCIA = new EditalRepositorioMemoria();

    private final List<Edital> editais = new ArrayList<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public EditalRepositorioMemoria() {
    }

    public static EditalRepositorioMemoria getInstancia() {
        return INSTANCIA;
    }

    @Override
    public Edital criarComId(Edital editalSemId) {
        Long id = sequencia.getAndIncrement();
        Edital edital = new Edital(
                id,
                editalSemId.getTitulo(),
                editalSemId.getNumero(),
                editalSemId.getAno(),
                editalSemId.getDataInicioSubmissao(),
                editalSemId.getDataFimSubmissao(),
                editalSemId.getDataInicioAvaliacao(),
                editalSemId.getDataFimAvaliacao()
        );
        editais.add(edital);
        return edital;
    }

    @Override
    public List<Edital> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(editais));
    }

    @Override
    public Edital atualizar(Edital editalAtualizado) {
        for (int i = 0; i < editais.size(); i++) {
            if (editais.get(i).getId().equals(editalAtualizado.getId())) {
                editais.set(i, editalAtualizado);
                return editalAtualizado;
            }
        }
        throw new IllegalArgumentException("Edital não encontrado para atualização.");
    }

    @Override
    public void limpar() {
        editais.clear();
        sequencia.set(1);
    }
}
