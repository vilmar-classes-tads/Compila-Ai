package br.edu.ifpe.repositorio;

import br.edu.ifpe.dominio.AnexoProjeto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class AnexoProjetoRepositorioMemoria {

    private static final List<AnexoProjeto> ANEXOS = new ArrayList<>();
    private static final AtomicLong SEQUENCIA = new AtomicLong(1);

    private AnexoProjetoRepositorioMemoria() {
    }

    public static AnexoProjeto criar(String nomeArquivo, String caminho, Long projetoId) {
        Long id = SEQUENCIA.getAndIncrement();
        AnexoProjeto anexo = new AnexoProjeto(id, nomeArquivo, caminho, projetoId);
        ANEXOS.add(anexo);
        return anexo;
    }

    public static Optional<AnexoProjeto> buscarPorId(Long id) {
        return ANEXOS.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public static List<AnexoProjeto> listarPorProjeto(Long projetoId) {
        List<AnexoProjeto> resultado = new ArrayList<>();
        for (AnexoProjeto anexo : ANEXOS) {
            if (anexo.getProjetoId().equals(projetoId)) {
                resultado.add(anexo);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public static void limpar() {
        ANEXOS.clear();
    }
}
