package br.edu.ifpe.dominio.excecao;

public class EditalEncerradoException extends RuntimeException {
    public EditalEncerradoException() {
        super("Edital encerrado para submissões.");
    }
}
