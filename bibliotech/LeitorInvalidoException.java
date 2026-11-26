/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : LeitorInvalidoException.java
 * Autor     : Anthony Pagani
 * Descricao : excecao para dados invalidos no cadastro de leitor (Aula 48).
 */

public class LeitorInvalidoException extends Exception {
    public LeitorInvalidoException(String mensagem) {
        super(mensagem);
    }
}