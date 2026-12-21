package br.edu.ifpe.servico;

import br.edu.ifpe.dominio.DadosProjeto;
import br.edu.ifpe.dominio.Edital;
import br.edu.ifpe.dominio.Ods;
import br.edu.ifpe.dominio.Projeto;
import br.edu.ifpe.dominio.excecao.EditalEncerradoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SubmissaoProjetoServicoTest {

    private DadosProjeto dadosValidos() {
        return new DadosProjeto(
                "Projeto X", "Resumo", List.of("java"),
                "Estudantes", "Tecnologia", "Recife",
                Set.of(Ods.ODS_4), true, "Edital 2026");
    }

    private Edital editalComFimEm(LocalDate fimSubmissao) {
        return new Edital(
                1L, "Edital 2026", 1, 2026,
                fimSubmissao.minusDays(30),
                fimSubmissao,
                fimSubmissao.plusDays(1),
                fimSubmissao.plusDays(10));
    }

    @Test
    void naoDeveSubmeterQuandoEditalEncerrado() {
        SubmissaoProjetoServico servico = new SubmissaoProjetoServico();
        Edital editalEncerrado = editalComFimEm(LocalDate.now().minusDays(10));

        assertThrows(EditalEncerradoException.class,
                () -> servico.submeter(dadosValidos(), editalEncerrado));
    }

    @Test
    void deveSubmeterNoUltimoDiaDoEdital() {
        SubmissaoProjetoServico servico = new SubmissaoProjetoServico();
        Edital edital = editalComFimEm(LocalDate.now());

        Projeto projeto = servico.submeter(dadosValidos(), edital);

        assertNotNull(projeto);
    }
}
