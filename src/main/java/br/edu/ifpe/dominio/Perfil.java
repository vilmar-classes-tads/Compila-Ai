package br.edu.ifpe.dominio;

public enum Perfil {
    COORDENADOR("ROLE_COORDENADOR"),
    AVALIADOR("ROLE_AVALIADOR"),
    ADMIN_GERAL("ROLE_ADMIN_GERAL"),
    GESTOR("ROLE_GESTOR"),
    DIRETOR("ROLE_DIRETOR");

    private final String role;

    Perfil(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
