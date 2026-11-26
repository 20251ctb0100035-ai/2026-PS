/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : ValidadorLeitor.java
 * Autor     : Anthony Pagani
 * Descricao : valida nome, matricula e limite antes de salvar o leitor (Aula 48).
 */

public class ValidadorLeitor {

    public static void validar(String nome, String matricula, int limite) throws LeitorInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new LeitorInvalidoException("O nome e obrigatorio.");
        }
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new LeitorInvalidoException("A matricula e obrigatoria.");
        }
        if (limite < 1 || limite > 5) {
            throw new LeitorInvalidoException("O limite deve ficar entre 1 e 5 livros.");
        }
    }
}