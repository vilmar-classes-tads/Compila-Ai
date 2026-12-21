package br.edu.ifpe.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Projeto {

    private final Long id;
    private final String titulo;
    private final String resumo;
    private final List<String> palavrasChave;
    private final String publicoAlvo;
    private final String areaTematica;
    private final String campus;
    private final Set<Ods> ods;
    private final boolean aceiteTermoCompromisso;
    private final StatusProjeto status;
    private final List<Anexo> anexos;
    private final Long editalId;
    private final List<Membro> membros;
    private final List<PlanoTrabalho> planos;

    public Projeto(
            Long id, String titulo, String resumo, List<String> palavrasChave,
            String publicoAlvo, String areaTematica, String campus,
            Set<Ods> ods, boolean aceiteTermoCompromisso, StatusProjeto status,
            List<Anexo> anexos) {
        this(id, titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus,
                ods, aceiteTermoCompromisso, status, anexos, null, List.of(), List.of());
    }

    public Projeto(
            Long id, String titulo, String resumo, List<String> palavrasChave,
            String publicoAlvo, String areaTematica, String campus,
            Set<Ods> ods, boolean aceiteTermoCompromisso, StatusProjeto status,
            List<Anexo> anexos, Long editalId, List<Membro> membros, List<PlanoTrabalho> planos) {
        this.id = id;
        this.titulo = titulo;
        this.resumo = resumo;
        this.palavrasChave = palavrasChave == null ? List.of() : List.copyOf(palavrasChave);
        this.publicoAlvo = publicoAlvo;
        this.areaTematica = areaTematica;
        this.campus = campus;
        this.ods = ods == null ? Set.of() : Set.copyOf(ods);
        this.aceiteTermoCompromisso = aceiteTermoCompromisso;
        this.status = status;
        this.anexos = anexos == null ? new ArrayList<>() : new ArrayList<>(anexos);
        this.editalId = editalId;
        this.membros = membros == null ? new ArrayList<>() : new ArrayList<>(membros);
        this.planos = planos == null ? new ArrayList<>() : new ArrayList<>(planos);
    }

    public boolean isEditavel() {
        return status == StatusProjeto.RASCUNHO || status == StatusProjeto.CORRECAO;
    }

    public Projeto comId(Long novoId) {
        return new Projeto(novoId, titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus,
                ods, aceiteTermoCompromisso, status, anexos, editalId, membros, planos);
    }

    public Projeto comAnexos(List<Anexo> novosAnexos) {
        return new Projeto(id, titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus,
                ods, aceiteTermoCompromisso, status, novosAnexos, editalId, membros, planos);
    }

    public Projeto comMembros(List<Membro> novosMembros) {
        return new Projeto(id, titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus,
                ods, aceiteTermoCompromisso, status, anexos, editalId, novosMembros, planos);
    }

    public Projeto comPlanos(List<PlanoTrabalho> novosPlanos) {
        return new Projeto(id, titulo, resumo, palavrasChave, publicoAlvo, areaTematica, campus,
                ods, aceiteTermoCompromisso, status, anexos, editalId, membros, novosPlanos);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getResumo() { return resumo; }
    public List<String> getPalavrasChave() { return Collections.unmodifiableList(palavrasChave); }
    public String getPublicoAlvo() { return publicoAlvo; }
    public String getAreaTematica() { return areaTematica; }
    public String getCampus() { return campus; }
    public Set<Ods> getOds() { return Collections.unmodifiableSet(ods); }
    public boolean isAceiteTermoCompromisso() { return aceiteTermoCompromisso; }
    public StatusProjeto getStatus() { return status; }
    public List<Anexo> getAnexos() { return Collections.unmodifiableList(anexos); }
    public Long getEditalId() { return editalId; }
    public List<Membro> getMembros() { return Collections.unmodifiableList(membros); }
    public List<PlanoTrabalho> getPlanos() { return Collections.unmodifiableList(planos); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Projeto projeto = (Projeto) o;
        return Objects.equals(id, projeto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
