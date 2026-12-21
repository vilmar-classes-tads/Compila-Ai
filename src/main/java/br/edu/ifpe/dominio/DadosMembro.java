package br.edu.ifpe.dominio;

public record DadosMembro(
        String nome,
        String cpf,
        String funcao,
        int cargaHoraria,
        TipoVinculo tipoVinculo) {
}
