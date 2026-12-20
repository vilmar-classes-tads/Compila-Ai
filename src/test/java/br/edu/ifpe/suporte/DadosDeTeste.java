package br.edu.ifpe.suporte;

import br.edu.ifpe.dominio.DadosCadastroUsuario;
import br.edu.ifpe.dominio.DadosProjeto;
import br.edu.ifpe.dominio.Ods;
import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Sexo;
import br.edu.ifpe.dominio.StatusProjeto;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.util.SenhaUtil;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class DadosDeTeste {

    public static final String CPF_ANA = "529.982.247-25";
    public static final String CPF_ANA_SEM_MASCARA = "52998224725";
    public static final String CPF_BRUNO = "390.533.447-05";
    public static final String EMAIL_ANA = "ana.teste@ifpe.edu.br";
    public static final String SENHA_ANA = "Abc123";

    public static final LocalDate INICIO_SUBMISSAO = LocalDate.of(2027, 2, 10);
    public static final LocalDate FIM_SUBMISSAO = LocalDate.of(2027, 2, 15);
    public static final LocalDate INICIO_AVALIACAO = LocalDate.of(2027, 2, 20);
    public static final LocalDate FIM_AVALIACAO = LocalDate.of(2027, 2, 25);

    private DadosDeTeste() {
    }

    public static DadosCadastroUsuario cadastroAna() {
        return cadastroAna(SENHA_ANA);
    }

    public static DadosCadastroUsuario cadastroAna(String senha) {
        return new DadosCadastroUsuario(
                "Ana Lima",
                CPF_ANA,
                EMAIL_ANA,
                senha,
                "Recife",
                "Computação",
                "Mestre",
                null,
                null,
                null,
                null);
    }

    public static DadosCadastroUsuario cadastro(
            String nome,
            String cpf,
            String email,
            String senha,
            String campus,
            String area,
            String titulacao) {
        return new DadosCadastroUsuario(
                nome, cpf, email, senha, campus, area, titulacao, null, null, null, null);
    }

    public static DadosProjeto propostaValida() {
        return proposta(Set.of(Ods.ODS_4), true);
    }

    public static DadosProjeto proposta(Set<Ods> ods, boolean aceiteTermo) {
        return new DadosProjeto(
                "Inclusão Digital",
                "Oficinas de informática",
                List.of("educação", "tecnologia"),
                "comunidade externa",
                "Educação",
                "Recife",
                ods,
                aceiteTermo);
    }

    public static DadosProjeto proposta(
            String titulo,
            String resumo,
            List<String> palavrasChave,
            String publicoAlvo,
            String areaTematica,
            String campus,
            Set<Ods> ods,
            boolean aceiteTermo) {
        return new DadosProjeto(
                titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus, ods, aceiteTermo);
    }

    public static DadosProjeto propostaComTitulo(String titulo) {
        DadosProjeto base = propostaValida();
        return new DadosProjeto(
                titulo,
                base.resumo(),
                base.palavrasChave(),
                base.publicoAlvo(),
                base.areaTematica(),
                base.campus(),
                base.ods(),
                base.aceiteTermoCompromisso());
    }

    public static DadosProjeto propostaListagem(String campus, String area, boolean submetido) {
        return propostaListagem(campus, area, submetido, null);
    }

    public static DadosProjeto propostaListagem(String campus, String area, boolean submetido, Long editalId) {
        return new DadosProjeto(
                "Projeto " + campus + " " + area,
                "Resumo de teste",
                List.of("teste"),
                "comunidade",
                area,
                campus,
                Set.of(Ods.ODS_4),
                submetido,
                editalId);
    }

    public static Usuario adminGeral() {
        return usuario("Admin Geral", "11144477735", "admin@ifpe.edu.br", "Recife", Perfil.ADMIN_GERAL);
    }

    public static Usuario gestorRecife() {
        return usuario("Gestor Recife", "15350946056", "gestor.recife@ifpe.edu.br", "Recife", Perfil.GESTOR);
    }

    public static Usuario diretorRecife() {
        return usuario("Diretor Recife", "74682489070", "diretor.recife@ifpe.edu.br", "Recife", Perfil.DIRETOR);
    }

    public static Usuario usuario(String nome, String cpf, String email, String campus, Perfil perfil) {
        return new Usuario(
                99L,
                nome,
                cpf,
                email,
                SenhaUtil.hash("senha123"),
                campus,
                "Gestão",
                "Especialização",
                null,
                Sexo.OUTRO,
                null,
                null,
                EnumSet.of(perfil));
    }

    public static StatusProjeto statusPermitido() {
        return StatusProjeto.SUBMETIDO;
    }

    public static StatusProjeto statusNaoPermitido() {
        return StatusProjeto.RASCUNHO;
    }
}
